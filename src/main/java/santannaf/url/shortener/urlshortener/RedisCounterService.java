package santannaf.url.shortener.urlshortener;

import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

@Service
public class RedisCounterService {
    //    private final RedisTemplate<String, Long> redisTemplate;
    private final ValueOperations<String, String> valueOperations;

    private static final long MIN_NUM = 14000000L;

    public RedisCounterService(ValueOperations<String, String> valueOperations) {
//        this.redisTemplate = redisTemplate;
        this.valueOperations = valueOperations;
    }

    /**
     * Inicializa o contador com um valor específico se ele não existir.
     * Se o contador já existir, seu valor não será alterado.
     *
     * @param key          A chave do contador no Redis.
     * @param initialValue O valor inicial a ser definido.
     */
    public void initializeCounter(String key, long initialValue) {
        // SETNX (SET if Not eXists) para garantir que o contador seja inicializado apenas uma vez
        valueOperations.setIfAbsent(key, String.valueOf(initialValue));
    }

    /**
     * Incrementa o contador pela quantidade especificada e retorna o novo valor.
     * Se o contador não existir, ele será inicializado em 0 antes do incremento.
     *
     * @param key   A chave do contador no Redis.
     * @param delta A quantidade para incrementar (ex: 1L para INCR, 10L para INCRBY).
     * @return O novo valor do contador após o incremento.
     */
    public Long incrementCounter(String key, long delta) {
        return valueOperations.increment(key, delta);
    }

    /**
     * Recupera o valor atual do contador.
     *
     * @param key A chave do contador no Redis.
     * @return O valor atual do contador como um Long, ou null se a chave não existir.
     */
    public Long getCounter(String key) {
        String value = valueOperations.get(key);
        return value != null ? Long.parseLong(value) : MIN_NUM;
    }

    /**
     * Exemplo de uso para simular o retorno de 14.000.000.
     * Este método incrementa o contador até ele atingir o valor desejado.
     * Note: Em um cenário real, você não faria um loop para milhões de incrementos em uma única chamada.
     * Isso é apenas para demonstrar como o valor pode ser alcançado.
     */
    public Long reachSpecificCounterValue(String key, long targetValue) {
        initializeCounter(key, 0); // Garante que o contador comece de 0 se não existir
        Long currentValue = getCounter(key);

        // Incrementa até o valor alvo. CUIDADO: Em produção, isto seria ineficiente para grandes números.
        // O INCR é para incrementos pontuais. Para definir um valor, use 'set'.
        while (currentValue != null && currentValue < targetValue) {
            currentValue = incrementCounter(key, 1L);
            if (currentValue != null && currentValue % 1000000 == 0) { // Log a cada milhão
                System.out.println("Counter " + key + " reached: " + currentValue);
            }
        }

        return currentValue;
    }
}

