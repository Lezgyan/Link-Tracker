package scrapper.db;

import scrapper.dto.LinkInfo;
import java.sql.ResultSet;
import java.util.AbstractMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.jetbrains.annotations.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;


@Repository
@AllArgsConstructor
@ConditionalOnProperty(name = "app.access-type", havingValue = "SQL")
public class JDBCStorage implements Storage {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<LinkInfo> linkMapper = (ResultSet rs, int rowNum) -> {
        LinkInfo info = new LinkInfo(
            rs.getLong("id"),
            rs.getString("url"),
            getTags(rs.getLong("id")),
            getFilters(rs.getLong("id"))
        );
        info.lastChecked(rs.getTimestamp("last_checked").toInstant());
        return info;
    };

    private List<String> getTags(Long linkId) {
        return jdbcTemplate.queryForList("SELECT tag FROM link_tag WHERE link_id = ?", String.class, linkId);
    }

    private List<String> getFilters(Long linkId) {
        return jdbcTemplate.queryForList("SELECT filter FROM link_filter WHERE link_id = ?", String.class, linkId);
    }

    @Override
    public void registerChat(Long chatId) {
        jdbcTemplate.update("insert into chat (id) values (?)", chatId);
    }

    @Override
    public void deleteChat(Long chatId) {
        jdbcTemplate.update("delete from chat where id = ?", chatId);
    }

    @Override
    public Set<LinkInfo> getLinks(Long chatId) {
        String s =
            """
            select l.* from link l
            join chat_link cl on cl.link_id = l.id
            where cl.chat_id = ?;
            """;
        return new HashSet<>(jdbcTemplate.query(s, linkMapper, chatId));
    }

    private Optional<LinkInfo> findByUrl(String url){
        List<LinkInfo> list = jdbcTemplate.query("select * from link where url = ?", linkMapper, url);
        if (list.isEmpty()){
            return Optional.empty();
        }
        return Optional.of(list.get(0));
    }

    private long getOrCreate(String url) {
        Optional<LinkInfo> linkInfo = findByUrl(url);

        if (linkInfo.isPresent()){
            return linkInfo.get().id();
        }
        jdbcTemplate.update("insert into link (url) values (?)", url);
        return findByUrl(url).get().id();
    }

    @Override
    public LinkInfo addLink(Long chatId, String url, List<String> tags, List<String> filters) {
        registerChat(chatId);

        Long id = getOrCreate(url);

        jdbcTemplate.update(
            "insert into chat_link(chat_id, link_id) values (?, ?)", chatId, id);

        tags.forEach(tag ->
            jdbcTemplate.update("insert into link_tag(link_id, tag) values (?,?)", id, tag));

        tags.forEach(filter ->
            jdbcTemplate.update("insert into link_filter(link_id, filter) values (?,?)", id, filter));

        return findByUrl(url).get();
    }

    @Override
    @Nullable
    public LinkInfo removeLink(Long chatId, String url) {
        Optional<LinkInfo> linkInfo = findByUrl(url);
        if (linkInfo.isEmpty()){
            return null;
        }

        Long id = linkInfo.get().id();
        jdbcTemplate.update("delete from chat_link where chat_id = ? and link_id = ?", chatId, id);

        Integer count = jdbcTemplate.queryForObject("select count(*) from chat_link where link_id = ?", Integer.class, id);


        if (Objects.equals(0, count)) {
            jdbcTemplate.update("delete from link where id = ?", id);
        }

        return linkInfo.get();

    }

    @Override
    public List<Map.Entry<Long, LinkInfo>> getAllLinksForCheck() {
        String s = "SELECT cl.chat_id, l.* FROM chat_link cl JOIN link l ON cl.link_id = l.id";
        return jdbcTemplate.query(s, (rs, rowNum) -> {
            Long chatId = rs.getLong("chat_id");
            Long linkId = rs.getLong("id");
            LinkInfo info = new LinkInfo(
                linkId,
                rs.getString("url"),
                getTags(linkId),
                getFilters(linkId)
            );
            info.lastChecked(rs.getTimestamp("last_checked").toInstant());
            return new AbstractMap.SimpleEntry<>(chatId, info);
        });
    }

    @Override
    public List<Long> getChatsTrackingUrl(String url) {
        return jdbcTemplate.queryForList(
            "select cd.chat_id from chat_link join link l on l.id = cd.link_id where l.url = ?", Long.class, url);
    }
}
