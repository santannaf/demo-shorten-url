package santannaf.url.shortener.urlshortener;

import org.hashids.Hashids;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ShortenUrlUseCase {
    private static final Logger LOGGER = LoggerFactory.getLogger(ShortenUrlUseCase.class);

    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int MIN_HASH_LENGTH = 4;
    private static final long ONE = 1L;
    private static final String MY_KEY = "my_key";
    private static final String MY_URLS = "my_urls";
    private static final long MIN_NUM = 14000000L;

    private final ShortenUrlByShortcodeRepository byShortcodeRepository;
    private final ValueOperations<String, String> valueOperations;

    public ShortenUrlUseCase(ShortenUrlByShortcodeRepository byShortcodeRepository,
                             ValueOperations<String, String> valueOperations) {
        this.byShortcodeRepository = byShortcodeRepository;
        this.valueOperations = valueOperations;
    }

    public String shortenUrl(RequestShortenUrl request) {
        String url = request.fetchUrl();

        String value = valueOperations.get(MY_URLS);
        long id = value != null ? Long.parseLong(value) : MIN_NUM;

        Hashids hashids = new Hashids(MY_KEY, MIN_HASH_LENGTH, ALPHABET);
        String hash = hashids.encode(id);

        var byShortcode = new ShortenUrlByShortcode(hash, id, url, LocalDateTime.now());

        Thread.ofVirtual().name("-save-cassandra", ONE).start(() -> {
            byShortcodeRepository.save(byShortcode);
        });

        valueOperations.increment(MY_URLS, ONE);
        valueOperations.set(hash, url);

        LOGGER.info("Shortened URL: {} -> {}", url, hash);

        return hash;
    }
}
