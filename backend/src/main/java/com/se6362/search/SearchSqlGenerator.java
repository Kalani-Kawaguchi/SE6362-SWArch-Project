/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: SearchSqlGenerator.java
    Description: implementation of query visitor which visits each
                query node in a query tree in order to generate SQL for the query
 */

package com.se6362.search;

import java.util.ArrayList;

public class SearchSqlGenerator implements QueryVisitor
{
    private final ArrayList<String> keywords = new ArrayList<>();
    private final boolean isCaseSensitive;

    public SearchSqlGenerator(boolean isCaseSensitive)
    {
        this.isCaseSensitive = isCaseSensitive;
    }

    // returns the list of keywords that must be inserted into the prepared SQL
    // statement
    public ArrayList<String> getKeywords()
    {
        return keywords;
    }

    // returns a prepared SQL statement with '?' in place of the keywords
    public String getSearchSQL(QueryNode root)
    {
        return getSearchSQL(root, null);
    }

    // returns a prepared SQL statement with an ORDER BY clause for sorting
    public String getSearchSQL(QueryNode root, PageRankStrategy sortStrategy)
    {
        keywords.clear();

        String orderBy = (sortStrategy != null) ? " " + sortStrategy.generateOrderBy().trim() : "";

        return "SELECT w.url, w.title, w.description, w.sponsorship_level " +
                "FROM WEB_DATA w " +
                "WHERE " + root.accept(this) +
                orderBy + ";";
    }

    // returns an SQL fragment for a specific keyword in the search query tree
    @Override
    public String visitKeyword(KeywordNode node)
    {
        String term = isCaseSensitive ? node.keyword() : node.keyword().toLowerCase();
        keywords.add(term);

        // Apply collation/binary to the parameter (?), NOT the column (k.keyword), to
        // preserve index seeks
        String comparison = isCaseSensitive ? "k.keyword = BINARY ?" : "k.keyword = ?";

        return "EXISTS (" +
                "SELECT 1 FROM KWIC_INDEX k " +
                "WHERE k.page_id = w.id AND " + comparison +
                ")";
    }

    // returns an SQL fragment for a binary node, which represents an expression
    // containing an AND or OR operator
    @Override
    public String visitBinary(BinaryNode node)
    {
        return "(" + node.left().accept(this) + " " + node.operator() + " " + node.right().accept(this) + ")";
    }

    // returns an SQL fragment for a NOT node
    @Override
    public String visitNot(NotNode node)
    {
        // Note: Matches pages in WEB_DATA that do not contain the sub-expression
        return "NOT (" + node.operand().accept(this) + ")";
    }
}
