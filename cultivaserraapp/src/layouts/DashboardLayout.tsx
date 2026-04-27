import { useState } from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";
import logoSidebar from "../images/logo_01.png";

type SidebarIconName = "dashboard" | "property" | "crop" | "planting" | "recommendation" | "logout" | "collapse";

const iconPaths: Record<SidebarIconName, string> = {
  dashboard: "M4 13h6V4H4v9Zm10 7h6V4h-6v16ZM4 20h6v-4H4v4Z",
  property: "M3 20h18M5 20V9l7-5 7 5v11M9 20v-6h6v6M7 11h2m6 0h2",
  crop: "M12 21V10m0 0C8 10 5 8 4 4c4 0 7 2 8 6Zm0 0c4 0 7-2 8-6-4 0-7 2-8 6Z",
  planting: "M7 3v4m10-4v4M4 9h16M5 5h14a1 1 0 0 1 1 1v14H4V6a1 1 0 0 1 1-1Zm5 10h4m-2-2v4",
  recommendation: "M9 21h6m-6-4h6m-3-15a7 7 0 0 0-4 12.74V16h8v-1.26A7 7 0 0 0 12 2Z",
  logout: "M10 17l5-5-5-5m5 5H3m7 8h8a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2h-8",
  collapse: "M15 18l-6-6 6-6",
};

function SidebarIcon({ name }: { name: SidebarIconName }) {
  return (
    <svg className="h-5 w-5 shrink-0" viewBox="0 0 24 24" aria-hidden="true" fill="none">
      <path d={iconPaths[name]} stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

const links: Array<{ to: string; label: string; icon: SidebarIconName }> = [
  { to: "/dashboard", label: "Dashboard", icon: "dashboard" },
  { to: "/propriedades", label: "Propriedades", icon: "property" },
  { to: "/culturas", label: "Culturas", icon: "crop" },
  { to: "/plantios", label: "Plantios", icon: "planting" },
  { to: "/recomendacoes", label: "Recomendacoes", icon: "recommendation" },
];

export function DashboardLayout() {
  const { usuario, logout } = useAuth();
  const navigate = useNavigate();
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false);

  function handleLogout() {
    logout();
    navigate("/", { replace: true });
  }

  return (
    <div className="h-screen min-h-screen w-full overflow-hidden bg-serra font-body text-mata">
      <div className="flex h-full min-h-0 w-full gap-6 px-4 py-6 lg:px-6">
        <aside
          className={`hidden h-full shrink-0 overflow-auto rounded-[2rem] bg-mata p-6 text-neblina shadow-card transition-all duration-300 lg:flex lg:flex-col ${
            sidebarCollapsed ? "w-24" : "w-72"
          }`}
        >
          <div className={`flex items-center ${sidebarCollapsed ? "justify-center" : "justify-between gap-3"}`}>
            {!sidebarCollapsed && <img src={logoSidebar} alt="CultivaSerra" className="h-20 w-auto rounded-2xl object-contain" />}
            <button
              type="button"
              onClick={() => setSidebarCollapsed((current) => !current)}
              className="flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl bg-white/5 text-neblina/80 transition hover:bg-white/10 hover:text-white"
              aria-label={sidebarCollapsed ? "Expandir sidebar" : "Recolher sidebar"}
              title={sidebarCollapsed ? "Expandir" : "Recolher"}
            >
              <span className={`transition-transform ${sidebarCollapsed ? "rotate-180" : ""}`}>
                <SidebarIcon name="collapse" />
              </span>
            </button>
          </div>
          <nav className="mt-8 flex flex-1 flex-col gap-2">
            {links.map((link) => (
              <NavLink
                key={link.to}
                to={link.to}
                title={sidebarCollapsed ? link.label : undefined}
                className={({ isActive }) =>
                  `flex items-center rounded-2xl px-4 py-3 text-sm transition ${
                    sidebarCollapsed ? "justify-center" : "gap-3"
                  } ${
                    isActive ? "bg-folha text-white" : "bg-white/5 text-neblina/80 hover:bg-white/10"
                  }`
                }
              >
                <SidebarIcon name={link.icon} />
                {!sidebarCollapsed && <span>{link.label}</span>}
              </NavLink>
            ))}
            <button
              type="button"
              onClick={handleLogout}
              title={sidebarCollapsed ? "Sair" : undefined}
              className={`mt-auto flex items-center rounded-2xl bg-white/5 px-4 py-3 text-sm text-neblina/80 transition hover:bg-white/10 ${
                sidebarCollapsed ? "justify-center" : "gap-3"
              }`}
            >
              <SidebarIcon name="logout" />
              {!sidebarCollapsed && <span>Sair</span>}
            </button>
          </nav>
        </aside>
        <div className="flex min-h-0 flex-1 flex-col">
          <header className="mb-6 flex shrink-0 flex-col gap-4 rounded-[2rem] bg-white/85 p-6 shadow-card md:flex-row md:items-center md:justify-between">
            <div>
              <p className="text-sm uppercase tracking-[0.22em] text-terra">CultivaSerra</p>
              <h2 className="font-display text-2xl text-mata">Bem-vindo, {usuario?.nome}</h2>
              <p className="mt-2 text-sm leading-6 text-mata/70">
                Plataforma para organizar propriedades, talhoes, analises e recomendacoes agricolas da serra capixaba.
              </p>
            </div>
            <button
              onClick={handleLogout}
              className="rounded-full bg-terra px-5 py-3 text-sm font-semibold text-white transition hover:bg-cafe"
            >
              Sair
            </button>
          </header>
          <main className="min-h-0 flex-1 overflow-auto rounded-[2rem] bg-white/80 p-6 shadow-card">
            <Outlet />
          </main>
        </div>
      </div>
    </div>
  );
}
