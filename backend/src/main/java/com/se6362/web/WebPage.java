/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: WebPage.java
    Description: module which stores metadata for a webpage (title, url, and descriptor).
                WebPage objects can either represent actual webpages on the web or
                index entries stored in the KWIC index.
 */

package com.se6362.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class WebPage implements Comparable<WebPage>
{
    private String title;
    private WebUrl url;
    private Descriptor descriptor;
    private int sponsorshipLevel;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public WebPage(String title, String url, String descriptor)
    {
        this.title = title;
        this.url = new WebUrl(url);
        this.descriptor = new Descriptor(descriptor);
        this.sponsorshipLevel = 0;
    }

    public WebPage(String title, String url, String descriptor, int sponsorshipLevel)
    {
        this.title = title;
        this.url = new WebUrl(url);
        this.descriptor = new Descriptor(descriptor);
        this.sponsorshipLevel = sponsorshipLevel;
    }

    public WebPage(String title, String url, Descriptor descriptor)
    {
        this.title = title;
        this.url = new WebUrl(url);
        this.descriptor = descriptor;
        this.sponsorshipLevel = 0;
    }

    // returns the title of the webpage
    public String getTitle()
    {
        return title;
    }

    // returns the url of the webpage
    public String getUrl()
    {
        return url.toString();
    }

    // returns the text describing the webpage (for KWIC index entries, this may be
    // shifted text)
    public Descriptor getDescriptor()
    {
        return descriptor;
    }

    // returns positive if >, negative if <, or zero if =
    @Override
    public int compareTo(WebPage other)
    {
        int descriptorComp = descriptor.toString().compareToIgnoreCase(other.descriptor.toString());
        if (descriptorComp != 0)
        {
            return descriptorComp;
        }
        else
        {
            return url.toString().compareToIgnoreCase(other.url.toString());
        }
    }

    // returns object serialized as a Json node
    public JsonNode toJsonNode()
    {
        ObjectNode json = MAPPER.createObjectNode();

        json.put("title", title);
        json.put("url", url.toString());
        json.put("description", descriptor.toString());
        json.put("sponsorship_level", this.sponsorshipLevel);

        return json;
    }
}
