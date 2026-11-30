/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: DatabaseManager.java
    Description: Maintains connection to SQL database and
                provides a set of standard queries and that may be performed
 */

package com.se6362.database;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.se6362.search.PageRankStrategy;
import com.se6362.search.QueryNode;
import com.se6362.search.SearchSqlGenerator;
import com.se6362.web.*;

@Repository
public class DatabaseManager
{
    // maps sql row to WebPage object
    private static final RowMapper<WebPage> PAGE_MAPPER = (row, rowNo) -> new WebPage(row.getString("Title"),
            row.getString("Url"), row.getString("Description"), row.getInt("sponsorship_level"));

    private final JdbcTemplate database;

    public DatabaseManager(JdbcTemplate database)
    {
        this.database = database;
    }

    // adds new webpages to KWIC index
    @Transactional
    public void addWebpages(PageList webpages, PageList indexEntries)
    {
        this.insertWebpages(webpages);
        this.insertIndexEntries(indexEntries);
    }

    // deletes webpages with matching URLS from KWIC index
    @Transactional
    public void deleteWebpages(List<String> urls)
    {
        String sql = "DELETE FROM WEB_DATA WHERE url = ?";

        database.batchUpdate(sql, new BatchPreparedStatementSetter()
        {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException
            {
                ps.setString(1, urls.get(i));
            }

            @Override
            public int getBatchSize()
            {
                return urls.size();
            }
        });
    }

    // adds a sponsorship to a WebPage stored in the database
    @Transactional
    public void addSponsorship(WebPage page, int level)
    {
        String sql = "UPDATE WEB_DATA SET sponsorship_level = ? WHERE url = ?";
        database.update(sql, level, page.getUrl());
    }

    // increments the number of times that a webpage has been accesses (i.e.
    // clicked) by any user
    @Transactional
    public void incrementAccessFrequency(WebPage page)
    {
        String sql = "UPDATE WEB_DATA SET access_frequency = access_frequency + 1 WHERE url = ?";
        database.update(sql, page.getUrl());
    }

    // returns the results of a user search
    @Transactional(readOnly = true)
    public PageList getSearchResults(QueryNode rootNode, PageRankStrategy sortStrategy, boolean isCaseSensitive)
    {
        PageList pageList = new PageList();

        // use an SQL generator to convert a parsed search query tree into an SQL
        // statement
        SearchSqlGenerator sqlGenerator = new SearchSqlGenerator(isCaseSensitive);
        String sql = sqlGenerator.getSearchSQL(rootNode, sortStrategy);

        for (WebPage page : database.query(
                sql,
                PAGE_MAPPER,
                sqlGenerator.getKeywords().toArray()))
        {
            pageList.append(page);
        }

        return pageList;
    }

    // returns a list of URLs for all webpages stored in the database
    public List<String> getAllUrls()
    {
        return database.query(
                "SELECT url FROM WEB_DATA ORDER BY id",
                (row, number) -> row.getString("url"));
    }

    // get the unique IDs, paired with the URLs, for every page sortored in the
    // databases
    private Map<String, Integer> getPageIds()
    {
        String sql = "SELECT id, url FROM WEB_DATA";

        return database.query(sql, rs ->
        {
            Map<String, Integer> pageIds = new HashMap<>();

            while (rs.next())
            {
                pageIds.put(rs.getString("url"), rs.getInt("id"));
            }

            return pageIds;
        });
    }

    // returns all keywords that being with a specific string
    @Transactional(readOnly = true)
    public List<String> getKeywordsStartingWith(String prefix, boolean caseSensitive)
    {
        String pattern = prefix
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_") + "%";

        // Avoid wrapping 'keyword' in functions so MySQL can use the B-Tree index
        String comparison = caseSensitive
                ? "keyword COLLATE utf8mb4_bin LIKE ? ESCAPE '!'"
                : "keyword LIKE ? ESCAPE '!'";

        String sql = "SELECT DISTINCT keyword FROM KWIC_INDEX WHERE " + comparison + " LIMIT 50";

        return database.query(sql, (row, number) -> row.getString("keyword"), pattern);
    }

    // returns keywords that the user may have spelled incorrectly in their search.
    @Transactional(readOnly = true)
    public List<String> getTypoCandidates(String searchTerm, int allowedErrors)
    {
        if (searchTerm == null || searchTerm.isBlank())
        {
            return List.of();
        }

        int length = searchTerm.length();
        int minLength = Math.max(2, length - allowedErrors);
        int maxLength = length + allowedErrors;

        String sql = """
                SELECT keyword
                FROM (
                    SELECT DISTINCT BINARY keyword AS keyword,
                           MATCH(keyword) AGAINST(? IN NATURAL LANGUAGE MODE) AS relevance
                    FROM KWIC_INDEX
                    WHERE MATCH(keyword) AGAINST(? IN NATURAL LANGUAGE MODE)
                      AND CHAR_LENGTH(keyword) BETWEEN ? AND ?
                ) AS candidates
                ORDER BY relevance DESC
                LIMIT 100
                """;

        return database.query(
                sql,
                (row, number) -> row.getString("keyword"),
                searchTerm,
                searchTerm,
                minLength,
                maxLength);
    }

    // inserts webpages into the database
    private void insertWebpages(PageList pages)
    {
        String sql = "INSERT IGNORE INTO WEB_DATA (title, url, description) VALUES (?, ?, ?);";
        database.batchUpdate(sql, new BatchPreparedStatementSetter()
        {

            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException
            {
                ps.setString(1, pages.getPage(i).getTitle());
                ps.setString(2, pages.getPage(i).getUrl());
                ps.setString(3, pages.getPage(i).getDescriptor().toString());
            }

            @Override
            public int getBatchSize()
            {
                return pages.getPageCount();
            }
        });
    }

    // inserts index entries into the KWIC index
    // NOTE: the indexed pages must have been inserted into the WEB_DATA table prior
    // to performing this operation
    private void insertIndexEntries(PageList pages)
    {
        String sql = "INSERT IGNORE INTO KWIC_INDEX (page_id, keyword, shift_amount) VALUES (?, ?, ?)";
        System.out.println("Retrieving page IDs...");
        Map<String, Integer> pageIds = getPageIds();
        System.out.println("Page ids have been retrieved.");

        database.batchUpdate(sql, new BatchPreparedStatementSetter()
        {

            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException
            {
                ps.setInt(1, pageIds.get(pages.getPage(i).getUrl()).intValue());
                ps.setString(2, pages.getPage(i).getDescriptor().getWord(0));
                ps.setInt(3, ((ShiftedDescriptor) pages.getPage(i).getDescriptor()).getShiftAmount());
            }

            @Override
            public int getBatchSize()
            {
                return pages.getPageCount();
            }
        });
    }
}
