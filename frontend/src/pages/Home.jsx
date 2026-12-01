/*
    SE 6362.001
    Course Project: Cyberminer Search Engine
    Team Members: Jonathan Loper (Leader), Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: Home.jsx
    Description: React component for home page, where team profile and documentation can be found
 */

import Phase1Presentation from "../documents/Phase1Presentation.pdf";
import Phase1ProjectDeliverable from "../documents/Phase1ProjectDeliverable.pdf";
import Phase2InterimReport from "../documents/Phase2InterimReport.pdf";
import Phase2Presentation from "../documents/Phase2Presentation.pdf";
import Phase2ProjectDeliverable from "../documents/Phase2ProjectDeliverable.pdf";
import PreliminaryProjectPlan from "../documents/PreliminaryProjectPlan.pdf";

const API_BASE_URL = process.env.API_BASE_URL;

export default function Home() {


    return (

        <main className="home-page">
            <section className="home-hero">
                <p className="eyebrow">SE 6362 · SOFTWARE ARCHITECTURE</p>

                <h1>
                    Software Architecture
                    <span> Project</span>
                </h1>

                <p className="home-description">
                    Welcome to our course project. Explore our team and
                    project documentation below.
                </p>
            </section>

            <section className="team-section">
                <h2>Our Team</h2>

                <ul className="team-list">
                    <li>Kalani Kawaguchi (Backend Developer)</li>
                    <li>Zhi Li (UI Designer)</li>
                    <li>Jonathan Loper (System Architect)</li>
                    <li>Mitchell Vu (Frontend Developer)</li>
                </ul>
            </section>

            <section className="documentation-section">
                <p className="eyebrow">PROJECT RESOURCES</p>
                <h2>Documentation</h2>

                <a className="documentation-link" href={PreliminaryProjectPlan} target="_blank" rel="noreferrer">
                    <span className="document-icon" aria-hidden="true">↗</span>
                    <span className="document-text">
                        <strong>Preliminary Project Plan</strong>
                        <span>View our initial project proposal</span>
                    </span>
                    <span className="document-arrow" aria-hidden="true">→</span>
                </a>
                <a className="documentation-link" href={Phase1Presentation} target="_blank" rel="noreferrer">
                    <span className="document-icon" aria-hidden="true">↗</span>
                    <span className="document-text">
                        <strong>Project Phase 1 Interim Presentation</strong>
                        <span>View our slides for project phase 1 interim presentation</span>
                    </span>
                    <span className="document-arrow" aria-hidden="true">→</span>
                </a>
                <a className="documentation-link" href={Phase1ProjectDeliverable} target="_blank" rel="noreferrer">
                    <span className="document-icon" aria-hidden="true">↗</span>
                    <span className="document-text">
                        <strong>Project Phase 1 Final Deliverable</strong>
                        <span>View our documentation for project phase 1</span>
                    </span>
                    <span className="document-arrow" aria-hidden="true">→</span>
                </a>
                <a className="documentation-link" href={Phase2InterimReport} target="_blank" rel="noreferrer">
                    <span className="document-icon" aria-hidden="true">↗</span>
                    <span className="document-text">
                        <strong>Project Phase 2 Interim Report</strong>
                        <span>View our interim report for project phase 2</span>
                    </span>
                    <span className="document-arrow" aria-hidden="true">→</span>
                </a>
                <a className="documentation-link" href={Phase2Presentation} target="_blank" rel="noreferrer">
                    <span className="document-icon" aria-hidden="true">↗</span>
                    <span className="document-text">
                        <strong>Project Phase 2 Final Presentation</strong>
                        <span>View our slides for project phase 2 presentation</span>
                    </span>
                    <span className="document-arrow" aria-hidden="true">→</span>
                </a>
                <a className="documentation-link" href={Phase2ProjectDeliverable} target="_blank" rel="noreferrer">
                    <span className="document-icon" aria-hidden="true">↗</span>
                    <span className="document-text">
                        <strong>Project Phase 2 Final Deliverable</strong>
                        <span>View our documentation for project phase 2</span>
                    </span>
                    <span className="document-arrow" aria-hidden="true">→</span>
                </a>
            </section>
        </main>
    );
}
