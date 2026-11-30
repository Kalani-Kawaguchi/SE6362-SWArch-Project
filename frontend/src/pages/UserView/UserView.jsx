/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: UserView.jsx
    Description: React component which displays a search interface with restricted privileges for general users
 */

import SearchInterface from "../../shared/SearchInterface.jsx";
import SearchResult from "../../shared/SearchResult.jsx";
import "../../styles/styles.css";

export default function Search() {
    return (
        <SearchInterface
            ResultComponent={SearchResult}
        />
    );
}