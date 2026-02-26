package santannaf.url.shortener.urlshortener;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@CrossOrigin(origins = "*")
public class ShortenUrlController {

    private final ShortenUrlUseCase shortenUrlUseCase;
    private final ResolveShortcodeUrlUseCase resolveUrlUseCase;

    public ShortenUrlController(ShortenUrlUseCase shortenUrlUseCase,
                                ResolveShortcodeUrlUseCase resolveUrlUseCase) {
        this.shortenUrlUseCase = shortenUrlUseCase;
        this.resolveUrlUseCase = resolveUrlUseCase;
    }

    record ShortenUrlRequest(
            String url
    ) implements RequestShortenUrl {
        @Override
        public String fetchUrl() {
            return url();
        }
    }

    record ShortenUrlResponse(String shortcode) {
    }

    @PostMapping("/api/v1/shorten")
    ResponseEntity<?> shortenUrl(@RequestBody ShortenUrlRequest request) {
        var shortcode = shortenUrlUseCase.shortenUrl(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{shortcode}")
                .buildAndExpand(shortcode)
                .toUri();

        return ResponseEntity.created(location)
                .body(new ShortenUrlResponse("http://localhost:8080/" + shortcode));
    }

    @GetMapping(path = {"/{shortcode}"})
    ResponseEntity<?> redirectToUrl(@PathVariable String shortcode) {
        String longUrl = resolveUrlUseCase.execute(shortcode);
        return ResponseEntity
                .status(HttpStatus.FOUND) // 302 (redirect temporário)
                .header(HttpHeaders.LOCATION, longUrl)
                .build();
    }
}
