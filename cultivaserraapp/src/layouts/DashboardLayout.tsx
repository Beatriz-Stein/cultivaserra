import { useEffect, useState } from "react";
import { NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import { FundoCultivo } from "../components/FundoCultivo";
import { useAuth } from "../hooks/useAuth";
import logoSidebar from "../images/logo_01.png";

type SidebarIconName = "dashboard" | "property" | "crop" | "planting" | "recommendation" | "logout" | "collapse" | "menu" | "close";

const iconPaths: Record<SidebarIconName, string> = {
  dashboard: "M4 13h6V4H4v9Zm10 7h6V4h-6v16ZM4 20h6v-4H4v4Z",
  property: "M3 20h18M5 20V9l7-5 7 5v11M9 20v-6h6v6M7 11h2m6 0h2",
  crop: "M12 21V10m0 0C8 10 5 8 4 4c4 0 7 2 8 6Zm0 0c4 0 7-2 8-6-4 0-7 2-8 6Z",
  planting: "M7 3v4m10-4v4M4 9h16M5 5h14a1 1 0 0 1 1 1v14H4V6a1 1 0 0 1 1-1Zm5 10h4m-2-2v4",
  recommendation: "M9 21h6m-6-4h6m-3-15a7 7 0 0 0-4 12.74V16h8v-1.26A7 7 0 0 0 12 2Z",
  logout: "M10 17l5-5-5-5m5 5H3m7 8h8a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2h-8",
  collapse: "M15 18l-6-6 6-6",
  menu: "M4 7h16M4 12h16M4 17h16",
  close: "M6 6l12 12M18 6 6 18",
};

function SidebarIcon({ name }: { name: SidebarIconName }) {
  return (
    <svg className="h-5 w-5 shrink-0" viewBox="0 0 24 24" aria-hidden="true" fill="none">
      <path d={iconPaths[name]} stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

const links: Array<{ to: string; label: string; icon: SidebarIconName }> = [
  { to: "/dashboard", label: "Painel", icon: "dashboard" },
  { to: "/propriedades", label: "Propriedades", icon: "property" },
  { to: "/plantios", label: "Plantios", icon: "planting" },
  { to: "/culturas", label: "Culturas", icon: "crop" },
  { to: "/recomendacoes", label: "Recomendações", icon: "recommendation" },
];

function iniciais(nome?: string) {
  if (!nome) return "?";
  const partes = nome.trim().split(/\s+/);
  return ((partes[0]?.[0] ?? "") + (partes.length > 1 ? partes[partes.length - 1][0] : "")).toUpperCase();
}

function Navegacao({ recolhido, aoNavegar }: { recolhido: boolean; aoNavegar?: () => void }) {
  return (
    <nav className="flex flex-col gap-1" aria-label="Menu principal">
      {links.map((link) => (
        <NavLink
          key={link.to}
          to={link.to}
          onClick={aoNavegar}
          title={recolhido ? link.label : undefined}
          className={({ isActive }) =>
            `group relative flex items-center rounded-2xl px-4 py-3 text-sm font-semibold transition duration-200 ${
              recolhido ? "justify-center" : "gap-3"
            } ${isActive ? "bg-white/15 text-white" : "text-neblina/70 hover:bg-white/10 hover:text-white"}`
          }
        >
          {({ isActive }) => (
            <>
              <span
                className={`absolute left-0 top-1/2 h-6 w-1 -translate-y-1/2 rounded-r-full bg-folha transition-opacity ${
                  isActive ? "opacity-100" : "opacity-0"
                }`}
              />
              <span className="transition-transform duration-200 group-hover:scale-110">
                <SidebarIcon name={link.icon} />
              </span>
              {!recolhido && <span>{link.label}</span>}
            </>
          )}
        </NavLink>
      ))}
    </nav>
  );
}

function CartaoUsuario({ recolhido, aoSair }: { recolhido: boolean; aoSair: () => void }) {
  const { usuario } = useAuth();
  return (
    <div className={`mt-auto flex items-center rounded-2xl bg-white/5 p-3 ${recolhido ? "flex-col gap-3" : "gap-3"}`}>
      <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-folha font-semibold text-white" title={usuario?.nome}>
        {iniciais(usuario?.nome)}
      </span>
      {!recolhido && (
        <div className="min-w-0 flex-1">
          <p className="truncate text-sm font-semibold text-white">{usuario?.nome}</p>
          <p className="truncate text-xs text-neblina/60">{usuario?.email}</p>
        </div>
      )}
      <button
        type="button"
        onClick={aoSair}
        title="Sair"
        aria-label="Sair do sistema"
        className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl text-neblina/70 transition hover:bg-white/10 hover:text-white"
      >
        <SidebarIcon name="logout" />
      </button>
    </div>
  );
}

export function DashboardLayout() {
  const { logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false);
  const [menuAberto, setMenuAberto] = useState(false);

  useEffect(() => {
    setMenuAberto(false);
  }, [location.pathname]);

  function handleLogout() {
    logout();
    navigate("/", { replace: true });
  }

  return (
    <div className="relative h-screen min-h-screen w-full overflow-hidden bg-serra font-body text-mata">
      <FundoCultivo />

      {/* Barra superior no celular */}
      <header className="relative z-20 flex items-center justify-between bg-mata px-4 py-3 text-white lg:hidden">
        <img src={logoSidebar} alt="CultivaSerra" className="h-10 w-auto rounded-xl object-contain" />
        <button
          type="button"
          onClick={() => setMenuAberto(true)}
          className="flex h-11 w-11 items-center justify-center rounded-xl bg-white/10 transition hover:bg-white/20"
          aria-label="Abrir menu"
          aria-expanded={menuAberto}
        >
          <SidebarIcon name="menu" />
        </button>
      </header>

      {/* Menu lateral no celular */}
      {menuAberto && (
        <div className="fixed inset-0 z-40 lg:hidden" role="dialog" aria-modal="true" aria-label="Menu">
          <button type="button" className="absolute inset-0 bg-mata/40 backdrop-blur-sm" onClick={() => setMenuAberto(false)} aria-label="Fechar menu" />
          <aside className="relative flex h-full w-72 max-w-[85%] flex-col gap-6 bg-mata p-5 text-neblina shadow-2xl">
            <div className="flex items-center justify-between">
              <img src={logoSidebar} alt="CultivaSerra" className="h-14 w-auto rounded-xl object-contain" />
              <button
                type="button"
                onClick={() => setMenuAberto(false)}
                className="flex h-10 w-10 items-center justify-center rounded-xl bg-white/10 hover:bg-white/20"
                aria-label="Fechar menu"
              >
                <SidebarIcon name="close" />
              </button>
            </div>
            <Navegacao recolhido={false} aoNavegar={() => setMenuAberto(false)} />
            <CartaoUsuario recolhido={false} aoSair={handleLogout} />
          </aside>
        </div>
      )}

      <div className="relative z-10 flex h-full min-h-0 w-full gap-6 p-3 sm:p-4 lg:p-6 max-lg:h-[calc(100%-64px)]">
        <aside
          className={`hidden h-full shrink-0 flex-col gap-8 overflow-auto rounded-[2rem] bg-mata p-5 text-neblina shadow-card transition-all duration-300 lg:flex ${
            sidebarCollapsed ? "w-24" : "w-72"
          }`}
        >
          <div className={`flex items-center ${sidebarCollapsed ? "justify-center" : "justify-between gap-3"}`}>
            {!sidebarCollapsed && <img src={logoSidebar} alt="CultivaSerra" className="h-16 w-auto rounded-2xl object-contain" />}
            <button
              type="button"
              onClick={() => setSidebarCollapsed((current) => !current)}
              className="flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl bg-white/5 text-neblina/80 transition hover:bg-white/10 hover:text-white"
              aria-label={sidebarCollapsed ? "Expandir menu" : "Recolher menu"}
              title={sidebarCollapsed ? "Expandir" : "Recolher"}
            >
              <span className={`transition-transform ${sidebarCollapsed ? "rotate-180" : ""}`}>
                <SidebarIcon name="collapse" />
              </span>
            </button>
          </div>
          <Navegacao recolhido={sidebarCollapsed} />
          <CartaoUsuario recolhido={sidebarCollapsed} aoSair={handleLogout} />
        </aside>

        <main className="min-h-0 flex-1 overflow-auto rounded-[2rem] border border-white/60 bg-white/70 p-4 shadow-card backdrop-blur-sm sm:p-6 lg:p-8">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
