package santannaf.url.shortener.urlshortener;

import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.LocalDateTime;

@Table("url_by_counter")
public record ShortenUrlByCounter(
        @PrimaryKey
        long counter,
        String shortcode,
        @Column("long_url")
        String url,
        @Column("created_at")
        LocalDateTime createdAt
) {
}
