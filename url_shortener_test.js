import http from 'k6/http';
import { check, sleep } from 'k6';
import { Counter } from 'k6/metrics';

// =========================================================================
// CONFIGURAÇÃO DO TESTE
// Ajuste estes valores conforme a sua necessidade
// =========================================================================
const BASE_URL = 'http://localhost:8080'; // URL base do seu backend Spring Boot
const SHORTEN_PATH = '/api/v1/shorten';    // Endpoint para encurtar a URL
const REDIRECT_PATH = '/';                // Base do endpoint de redirecionamento (ex: /r/{hash})

// Nomes dos campos no JSON de resposta do backend
// Ajuste se o seu backend retornar, por exemplo, 'shortcode' ao invés de 'hash'
const HASH_RESPONSE_FIELD = 'shortcode';

// =========================================================================
// OPÇÕES DO K6
// Define o perfil de carga do teste
// =========================================================================
export let options = {
    // Define os estágios do teste (ramp-up, hold, ramp-down)
    // Exemplo:
    // - 1 min para subir para 10 VUs
    // - 3 min mantendo 10 VUs
    // - 1 min para descer para 0 VUs
    stages: [
        { duration: '1m', target: 10 },  // Ramp-up para 10 VUs
        { duration: '3m', target: 10 },  // Mantém 10 VUs
        { duration: '1m', target: 0 },   // Ramp-down para 0 VUs
    ],
    // Você pode usar 'vus' e 'duration' para um teste mais simples:
    // vus: 10,
    // duration: '5m',

    thresholds: {
        // A taxa de falhas HTTP (erros 4xx, 5xx) deve ser menor que 1%
        'http_req_failed': ['rate<0.01'],
        // 95% das requisições devem responder em menos de 500ms
        'http_req_duration{scenario:shorten}': ['p(95)<500'],
        'http_req_duration{scenario:redirect}': ['p(95)<200'], // Redirecionamento deve ser rápido
    },
};

// =========================================================================
// FUNÇÃO DEFAULT (FLUXO DO USUÁRIO)
// Cada VU executa esta função repetidamente
// =========================================================================
export default function () {
    // 1. Geração de URL única para simular diferentes requisições
    // Isso ajuda a evitar cache excessivo no backend para a operação de encurtar
    const uniqueUrl = `https://example.com/long-url-${__VU}-${__ITER}-${Date.now()}`;
    const shortenPayload = JSON.stringify({ url: uniqueUrl });

    // -----------------------------------------------------
    // PASSO 1: Encurtar a URL (Escrita)
    // -----------------------------------------------------
    let shortenRes = http.post(
        `${BASE_URL}${SHORTEN_PATH}`,
        shortenPayload,
        {
            tags: { scenario: 'shorten' }, // Tag para diferenciar as métricas
            headers: { 'Content-Type': 'application/json' },
        }
    );

    // Verifica se o encurtamento foi bem-sucedido (status 201)
    check(shortenRes, {
        'shorten: status is 201': (r) => r.status === 201,
    });

    let hash = null;
    if (shortenRes.status === 201) {
        try {
            hash = shortenRes.json(HASH_RESPONSE_FIELD);
            check(hash, {
                'shorten: hash is present in response': (h) => h !== null && h !== undefined && h.length > 0,
            });
        } catch (e) {
            console.error(`VU: ${__VU}, Iter: ${__ITER} - Erro ao parsear JSON de encurtamento: ${e.message}, Resposta: ${shortenRes.body}`);
        }
    }

    // Se não obteve o hash, para a iteração para evitar erro no redirect
    if (!hash) {
        sleep(1); // Espera um pouco antes de tentar a próxima iteração
        return;
    }

    // -----------------------------------------------------
    // PASSO 2: Redirecionar para a URL encurtada (Leitura)
    // -----------------------------------------------------
    const redirectUrl = hash;
    let redirectRes = http.get(
        redirectUrl,
        {
            tags: { scenario: 'redirect' }, // Tag para diferenciar as métricas
            redirects: 0, // Não seguir o redirect, apenas verificar o 302
        }
    );

    // Verifica se o redirecionamento retornou 302
    check(redirectRes, {
        'redirect: status is 302': (r) => r.status === 302,
        'redirect: Location header is present': (r) => r.headers && r.headers.Location !== undefined,
        'redirect: Location header points to original URL': (r) => r.headers.Location === uniqueUrl,
    });

    // Tempo de espera entre as iterações de cada Virtual User
    // Simula um "tempo de pensamento" do usuário
    sleep(1);
}
