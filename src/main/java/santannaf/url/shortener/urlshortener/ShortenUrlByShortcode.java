package santannaf.url.shortener.urlshortener;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.LocalDateTime;

@Table("url_by_shortcode")
public record ShortenUrlByShortcode(
        @PrimaryKey
        String shortcode,
        long counter,
        @Column("long_url")
        String url,
        @Column("created_at")
        LocalDateTime createdAt
) {
}
