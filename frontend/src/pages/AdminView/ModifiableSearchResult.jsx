/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: ModifiableSearchResult.jsx
    Description: Extension of search result React component that contains
                    form fields for sponsoring and deleting webpages.
 */

import { useState } from "react";
import SearchResult from "../../shared/SearchResult.jsx";
import "../../styles/styles.css";

export default function ModifiableSearchResult({
    title,
    url,
    description,
    isDelete,
    isSponsor,
    sponsorshipLevel,
    onDeleteChange,
    onSponsorChange,
    onSponsorshipLevelChange
}) {


    const handleDeleteChange = (event) => {
        const checked = event.target.checked;

        onDeleteChange(checked);

        // removes sponsorships when delete is checked
        if (checked) {
            onSponsorChange(false);
            onSponsorshipLevelChange(0);
        }
    };

    const handleSponsorChange = (event) => {
        const checked = event.target.checked;

        onSponsorChange(checked);
        onSponsorshipLevelChange(checked ? 1 : 0);
    };

    const handleSponsorshipLevelChange = (event) => {
        const value = Number.parseInt(event.target.value, 10);

        if (Number.isNaN(value)) {
            onSponsorshipLevelChange(1);
            return;
        }

        onSponsorshipLevelChange(Math.max(1, Math.min(5, value)));
    };

    return (
        <SearchResult
            title={title}
            url={url}
            description={description}
        >
            <label className="checkbox-option">
                <input
                    type="checkbox"
                    checked={isDelete}
                    onChange={handleDeleteChange}
                />
                Delete
            </label>

            <label className="checkbox-option">
                <input
                    type="checkbox"
                    checked={isSponsor}
                    disabled={isDelete}
                    onChange={handleSponsorChange}
                />
                Sponsored
            </label>

            <label>
                Sponsorship Level
                <input
                    type="number"
                    min="0"
                    max="5"
                    step="1"
                    value={sponsorshipLevel}
                    disabled={!isSponsor || isDelete}
                    onChange={handleSponsorshipLevelChange}
                />
            </label>
        </SearchResult>
    );
}