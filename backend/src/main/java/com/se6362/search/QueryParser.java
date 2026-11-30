/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: QueryParser.java
    Description: Module to parse a query string, first into tokens, and then into a parse tree
 */

package com.se6362.search;

import java.util.ArrayList;

public class QueryParser
{
    private String queryString;
    private ArrayList<String> tokens;
    private QueryNode root;
    int tokenIndex;

    public QueryParser(String queryString)
    {
        this.queryString = queryString;
        parseQueryString();
    }

    // returns the root of the parsed query tree
    public QueryNode getParseTreeRoot()
    {
        return root;
    }

    // parses the query string
    private void parseQueryString()
    {
        if (queryString == null)
        {
            throw new IllegalArgumentException("Query string cannot be null.");
        }

        tokens = parseTokens();
        tokenIndex = 0;

        if (tokens.isEmpty())
        {
            throw new IllegalArgumentException("Query cannot be empty.");
        }

        root = parseExpression(false);

        if (tokenIndex != tokens.size())
        {
            throw new IllegalArgumentException("Unexpected token: " +
                    tokens.get(tokenIndex));
        }
    }

    // parses a keyword into a keyword node
    private QueryNode parseKeyword()
    {
        if (tokenIndex >= tokens.size())
        {
            throw new IllegalArgumentException("Keyword expected at end of query.");
        }

        if (isKeyword(tokens.get(tokenIndex)))
        {
            QueryNode keywordNode = new KeywordNode(tokens.get(tokenIndex));
            tokenIndex++;
            return keywordNode;
        }
        else
        {
            throw new IllegalArgumentException("Invalid keyword: " + tokens.get(tokenIndex));
        }
    }

    // pareses an entire expression, either the root expression, or a subexpression
    // contained within parentheses
    private QueryNode parseExpression(boolean isInParentheses)
    {
        QueryNode root = parseAndExpression();

        while (tokenIndex < tokens.size() &&
                !tokens.get(tokenIndex).equals(")"))
        {
            if (tokens.get(tokenIndex).equals("OR"))
            {
                tokenIndex++;
            }

            QueryNode right = parseAndExpression();

            root = new BinaryNode("OR", root, right);
        }

        if (isInParentheses)
        {
            if (tokenIndex >= tokens.size() ||
                    !tokens.get(tokenIndex).equals(")"))
            {
                throw new IllegalArgumentException("Missing closing parenthesis.");
            }

            tokenIndex++;
        }

        return root;
    }

    // parses an expression with multiple symbols separated by conjunction (AND)
    private QueryNode parseAndExpression()
    {
        QueryNode root = parseSymbol();

        while (tokenIndex < tokens.size() &&
                tokens.get(tokenIndex).equals("AND"))
        {
            tokenIndex++;

            QueryNode right = parseSymbol();

            root = new BinaryNode("AND", root, right);
        }

        return root;
    }

    // parese a symbol, which is either an expression or a keyword, and is
    // optionally preceeded by NOT
    private QueryNode parseSymbol()
    {
        if (tokenIndex >= tokens.size())
        {
            throw new IllegalArgumentException("Symbol expected at end of query.");
        }

        if (tokens.get(tokenIndex).equals("NOT"))
        {
            tokenIndex++;
            return new NotNode(parseSymbol());
        }
        else if (tokens.get(tokenIndex).equals("("))
        {
            tokenIndex++;
            return parseExpression(true);
        }
        else
        {
            return parseKeyword();
        }
    }

    // check if a word is a keyword
    private boolean isKeyword(String keyword)
    {
        if (keyword.isEmpty() ||
                keyword.equals("AND") ||
                keyword.equals("OR") ||
                keyword.equals("NOT"))
        {
            return false;
        }

        for (int i = 0; i < keyword.length(); i++)
        {
            if (!isKeywordCharacter(keyword.charAt(i)))
            {
                return false;
            }
        }

        return true;
    }

    // parse a query into tokens,
    // possible tokens are words, open parentheses, and closing parentheses
    private ArrayList<String> parseTokens()
    {
        int index = 0;
        ArrayList<String> tokens = new ArrayList<>();

        while (index < queryString.length())
        {
            if (Character.isWhitespace(queryString.charAt(index)))
            {
                index++;
            }
            else if (queryString.charAt(index) == '(')
            {
                tokens.add("(");
                index++;
            }
            else if (queryString.charAt(index) == ')')
            {
                tokens.add(")");
                index++;
            }
            else if (isKeywordCharacter(queryString.charAt(index)))
            {
                int endIndex = index + 1;

                while (endIndex < queryString.length() &&
                        isKeywordCharacter(queryString.charAt(endIndex)))
                {
                    endIndex++;
                }

                tokens.add(queryString.substring(index, endIndex));
                index = endIndex;
            }
            else
            {
                throw new IllegalArgumentException("Character '" +
                        queryString.charAt(index) + "' is illegal.");
            }
        }

        return tokens;
    }

    // checks if a characeter is allowed to belong to a keyword
    private boolean isKeywordCharacter(char c)
    {
        return c != '(' && c != ')' && !Character.isWhitespace(c);
    }
}