package santannaf.url.shortener.urlshortener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;

@Service
public class ResolveShortcodeUrlUseCase {
    private static final Logger LOGGER = LoggerFactory.getLogger(ResolveShortcodeUrlUseCase.class);

    private final ShortenUrlByShortcodeRepository byShortcodeRepository;
    private final ValueOperations<String, String> cache;

    public ResolveShortcodeUrlUseCase(ShortenUrlByShortcodeRepository byShortcodeRepository,
                                      ValueOperations<String, String> cache) {
        this.byShortcodeRepository = byShortcodeRepository;
        this.cache = cache;
    }

    public String execute(String shortcode) {
        String longURL = cache.get(shortcode);

        if (longURL != null) {
            LOGGER.info("Cache hit for shortcode {}", shortcode);
            return longURL;
        }

        var url = byShortcodeRepository.findById(shortcode);

        if (url.isEmpty()) throw new RuntimeException("Shortcode not found");

        return url.get().url();
    }
}
