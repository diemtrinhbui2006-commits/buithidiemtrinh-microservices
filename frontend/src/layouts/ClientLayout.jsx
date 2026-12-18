import { useEffect, useState } from "react";
import { Outlet, useLocation } from "react-router-dom";
import Footer from "../components/Footer";
import Header from "../components/Header";
import LoginPage from "../pages/client/LoginPage";

export default function ClientLayout({ cartCount }) {
  const location = useLocation();
  const [authOpen, setAuthOpen] = useState(Boolean(location.state?.openAuth));

  useEffect(() => {
    const onOpen = () => setAuthOpen(true);
    window.addEventListener("open-auth-modal", onOpen);
    return () => window.removeEventListener("open-auth-modal", onOpen);
  }, []);

  useEffect(() => {
    if (location.state?.openAuth) {
      setAuthOpen(true);
    }
  }, [location.state]);

  return (
    <div className="app-shell">
      <Header cartCount={cartCount} />
      <main className="main-content">
        <Outlet />
      </main>
      <Footer />
      {authOpen && <LoginPage isModal onClose={() => setAuthOpen(false)} />}
    </div>
  );
}
