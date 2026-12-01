/*
    SE 6362.001
    Course Project: KWIC Index System
    Team Members: Jonathan Loper, Kalani Kawaguchi, Zhi Li, Mitchell Vu
    File Name: App.jsx
    Description: Root react component
 */

import { HashRouter, Routes, Route, NavLink, Link } from "react-router-dom";
import Home from "./pages/Home.jsx";
import Admin from "./pages/AdminView/AdminView.jsx";
import Search from "./pages/UserView/UserView.jsx";
import AddWebPages from "./pages/WebpageAdder/AddWebPages.jsx";
import { useEffect, useState } from "react";
import Phase1Presentation from "./documents/Phase1Presentation.pdf";
import Phase1ProjectDeliverable from "./documents/Phase1ProjectDeliverable.pdf";
import Phase2InterimReport from "./documents/Phase2InterimReport.pdf";
import Phase2Presentation from "./documents/Phase2Presentation.pdf";
import Phase2ProjectDeliverable from "./documents/Phase2ProjectDeliverable.pdf";
import PreliminaryProjectPlan from "./documents/PreliminaryProjectPlan.pdf";
import "./styles/styles.css";

const API_BASE_URL = process.env.API_BASE_URL;

export default function App() {
  const [isAddModalOpen, setIsAddModalOpen] = useState(false);
  const [backendStatus, setBackendStatus] = useState(
    "Checking backend status...",
  );

  const handlePagesAdded = () => {
    // Refresh the current search after adding webpages.
    setIsAddModalOpen(false);
  };

  // Check whether the backend is reachable.
  useEffect(() => {
    let cancelled = false;

    fetch(API_BASE_URL, { mode: "no-cors" })
      .then(() => {
        if (!cancelled) {
          setBackendStatus("Backend connected");
        }
      })
      .catch(() => {
        if (!cancelled) {
          setBackendStatus("Backend unavailable");
        }
      });

    return () => {
      cancelled = true;
    };
  }, []);


  return (
    <div className="app-shell">


      <HashRouter>
        <header className="topbar">
          <Link className="brand" to="/">
            <span className="brand-icon" aria-hidden="true">
              SE 6362
            </span>
            <span>Course Project</span>
          </Link>

          <nav>
            <NavLink to="/">Home</NavLink>
            <NavLink to="/search">User View</NavLink>
            <NavLink to="/kwic">Admin View</NavLink>

          </nav>

          <button
            type="button"
            className="admin-add-button"
            onClick={() => setIsAddModalOpen(true)}
          >
            + Add Webpages
          </button>
        </header>

        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/kwic" element={<Admin />} />
          <Route path="/search" element={<Search />} />
        </Routes>
      </HashRouter>


      <footer>
        <div>
          <strong>
            SE 6362 · Software Architecture
          </strong>

          <p>
            Kalani Kawaguchi · Zhi Li · Jonathan Loper · Mitchell Vu
          </p>
        </div>
        <div className="footer-document-links">
          <a href={PreliminaryProjectPlan}>
            Preliminary Project Plan ↗
          </a>
          <a href={Phase1Presentation}>
            Project Phase 1 Interim Presentation ↗
          </a>
          <a href={Phase1ProjectDeliverable}>
            Project Phase 1 Final Deliverable ↗
          </a>
          <a href={Phase2InterimReport}>
            Project Phase 2 Interim Report ↗
          </a>
          <a href={Phase2Presentation}>
            Project Phase 2 Final Presentation ↗
          </a>
          <a href={Phase2ProjectDeliverable}>
            Project Phase 2 Final Deliverable ↗
          </a>
        </div>

      </footer>


      {isAddModalOpen && (
        <div
          className="add-pages-overlay"
          onClick={() => setIsAddModalOpen(false)}
        >
          <div
            className="add-pages-modal"
            role="dialog"
            aria-modal="true"
            aria-labelledby="add-pages-title"
            onClick={(event) => event.stopPropagation()}
          >
            <button
              type="button"
              className="add-pages-close"
              aria-label="Close"
              onClick={() => setIsAddModalOpen(false)}
            >
              &times;
            </button>

            <AddWebPages
              onSuccess={handlePagesAdded}
            />
          </div>
        </div>
      )}
    </div>


  );
}
