package santannaf.url.shortener.urlshortener;

import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShortenUrlByShortcodeRepository extends CassandraRepository<ShortenUrlByShortcode, String> {
}
