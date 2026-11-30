/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: WebUrl.java
    Description: module with stores a string representing a web URL
 */

package com.se6362.web;

import java.net.URI;
import java.net.URL;

public class WebUrl
{
    private String url;

    public WebUrl(String url)
    {

        if (!isValidWebPageUrl(url))
        {
            throw new IllegalArgumentException("url format incorrect: " + url);
        }
        this.url = url;
    }

    // checks if the urls has a valid syntax, with an http or https protocol
    public static boolean isValidWebPageUrl(String urlString)
    {
        if (urlString.isBlank())
        {
            return true;
        }
        try
        {
            URI uri = new URI(urlString);
            URL url = uri.toURL();
            String protocol = url.getProtocol();
            return "http".equals(protocol) || "https".equals(protocol);
        }
        catch (Exception e)
        {
            return false;
        }
    }

    // returns the string containing the url
    public String toString()
    {
        return url;
    }
}
