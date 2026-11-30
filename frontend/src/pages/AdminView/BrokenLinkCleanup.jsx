
/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: BrokenLinkCleanup.jsx
    Description: React component with options to find all broken links and delete them
 */

import { useState } from "react";

export default function BrokenLinkCleanup({
    apiBaseUrl,
    disabled,
    onDeleted
}) {
    const [results, setResults] = useState(null);
    const [busy, setBusy] = useState(false);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");

    const broken = (results ?? []).filter((result) => result.status === "BROKEN");

    const unknown = (results ?? []).filter((result) => result.status === "UNKNOWN");

    // scans database for broken links
    const scan = async () => {
        setBusy(true);
        setError("");
        setMessage("");
        setResults(null);

        try {
            const response = await fetch(
                `${apiBaseUrl}/api/kwic/scan`,
                {
                    method: "POST"
                }
            );

            if (!response.ok) {
                throw new Error(
                    response.status === 409
                        ? "A link check is already running. Try again shortly."
                        : `The request failed (HTTP ${response.status}).`
                );
            }

            const data = await response.json();

            if (!Array.isArray(data)) {
                throw new Error("Unexpected scan response.");
            }

            setResults(data);
        } catch (error) {
            setError(error.message);
        } finally {
            setBusy(false);
        }
    };

    // deletes all broken lines found during scan
    const deleteBroken = async () => {
        if (!window.confirm(
            `Delete all ${broken.length} broken links? This cannot be undone.`
        )) {
            return;
        }

        setBusy(true);
        setError("");
        setMessage("");

        try {
            const response = await fetch(
                `${apiBaseUrl}/api/kwic/delete`,
                {
                    method: "DELETE",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(broken.map((result) => result.url))
                }
            );

            if (!response.ok) {
                throw new Error(
                    response.status === 409
                        ? "A link check is already running. Try again shortly."
                        : `The request failed (HTTP ${response.status}).`
                );
            }


            setMessage("Broken links have been deleted.");

            onDeleted();
        } catch (error) {
            setError(`${error.message} Run another scan before retrying.`);
        } finally {
            setResults(null);
            setBusy(false);
        }
    };

    return (
        <section aria-labelledby="broken-links-heading" aria-busy={busy}>
            <h2 id="broken-links-heading">Broken Links</h2>

            <button type="button"
                onClick={scan}
                disabled={disabled || busy}
            >
                {busy ? "Checking links..." : "Check for broken links"}
            </button>

            {disabled && (
                <p>Save or cancel your manual changes before checking links.</p>
            )}

            {results !== null && (
                <>
                    <p role="status">
                        {results.length} entries reviewed · {" "}
                        {broken.length} broken · {" "}
                        {unknown.length} inconclusive
                    </p>

                    {broken.length > 0 && (
                        <>
                            <ul>
                                {broken.map((result) => (
                                    <li key={result.url}>
                                        {result.url} - {result.reason}
                                    </li>
                                ))}
                            </ul>

                            <button
                                type="button"
                                onClick={deleteBroken}
                                disabled={disabled || busy}
                            >
                                Delete all confirmed broken links
                            </button>
                        </>
                    )}

                    {unknown.length > 0 && (
                        <details>
                            <summary>Links kept for manual review</summary>
                            <ul>
                                {unknown.map((result) => (
                                    <li key={result.url}>
                                        {result.url} - {result.reason}
                                    </li>
                                ))}
                            </ul>
                        </details>
                    )}
                </>
            )}

            {message && <p role="status">{message}</p>}
            {error && <p role="alert">{error}</p>}
        </section>
    );
}
