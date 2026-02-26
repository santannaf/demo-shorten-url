package santannaf.url.shortener.urlshortener;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "*")
public class CounterController {

    private final RedisCounterService redisCounterService;

    public CounterController(RedisCounterService redisCounterService) {
        this.redisCounterService = redisCounterService;
    }

    @PostMapping("/counter/{key}/increment")
    public Long increment(@PathVariable String key) {
        // Incrementa o contador "key" por 1
        return redisCounterService.incrementCounter(key, 1L);
    }

    @GetMapping("/counter/{key}")
    public Long getCounterValue(@PathVariable String key) {
        return redisCounterService.getCounter(key);
    }

    @PostMapping("/counter/{key}/setInitial/{value}")
    public String setInitialCounter(@PathVariable String key, @PathVariable long value) {
        redisCounterService.initializeCounter(key, value);
        return "Counter " + key + " initialized to " + value;
    }

    // Exemplo para atingir um valor específico (como 14.000.000)
    // **Atenção**: Este endpoint fará múltiplos incrementos em sequência,
    // o que pode ser lento para valores muito grandes.
    // Em um cenário real, você definiria o valor diretamente ou faria incrementos pontuais.
    @PostMapping("/counter/{key}/reach/{targetValue}")
    public Long reachTargetCounterValue(@PathVariable String key, @PathVariable long targetValue) {
        return redisCounterService.reachSpecificCounterValue(key, targetValue);
    }
}
