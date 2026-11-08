import { useEffect, useRef, useState } from "react";
import { NavLink, Outlet, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";
import logo from "../images/logo-icone.png";

type IconName = "dashboard" | "property" | "crop" | "planting" | "recommendation" | "logout" | "chevron";

const iconPaths: Record<IconName, string> = {
  dashboard: "M3 11.5 12 4l9 7.5M5 10v10h5v-6h4v6h5V10",
  property: "M4 20V9l8-5 8 5v11M9 20v-5h6v5M4 20h16",
  crop: "M12 21V10m0 0C8 10 5 8 4 4c4 0 7 2 8 6Zm0 0c4 0 7-2 8-6-4 0-7 2-8 6Z",
  planting: "M7 3v4m10-4v4M4 9h16M5 5h14a1 1 0 0 1 1 1v14H4V6a1 1 0 0 1 1-1Zm5 10h4m-2-2v4",
  recommendation: "M9 21h6m-6-4h6m-3-15a7 7 0 0 0-4 12.74V16h8v-1.26A7 7 0 0 0 12 2Z",
  logout: "M10 17l5-5-5-5m5 5H3m7 8h8a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2h-8",
  chevron: "m6 9 6 6 6-6",
};

function Icone({ name, className = "h-6 w-6" }: { name: IconName; className?: string }) {
  return (
    <svg className={`${className} shrink-0`} viewBox="0 0 24 24" aria-hidden="true" fill="none">
      <path d={iconPaths[name]} stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

const links: Array<{ to: string; label: string; icon: IconName }> = [
  { to: "/dashboard", label: "Início", icon: "dashboard" },
  { to: "/propriedades", label: "Propriedades", icon: "property" },
  { to: "/plantios", label: "Plantios", icon: "planting" },
  { to: "/recomendacoes", label: "O que plantar", icon: "recommendation" },
  { to: "/culturas", label: "Culturas", icon: "crop" },
];

function iniciais(nome?: string) {
  if (!nome) return "?";
  const partes = nome.trim().split(/\s+/);
  return ((partes[0]?.[0] ?? "") + (partes.length > 1 ? partes[partes.length - 1][0] : "")).toUpperCase();
}

function MenuConta() {
  const { usuario, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [aberto, setAberto] = useState(false);
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => setAberto(false), [location.pathname]);
  useEffect(() => {
    if (!aberto) return;
    function fechar(evento: MouseEvent) {
      if (ref.current && !ref.current.contains(evento.target as Node)) setAberto(false);
    }
    document.addEventListener("mousedown", fechar);
    return () => document.removeEventListener("mousedown", fechar);
  }, [aberto]);

  return (
    <div className="relative" ref={ref}>
      <button
        type="button"
        onClick={() => setAberto((atual) => !atual)}
        aria-expanded={aberto}
        aria-label="Menu da conta"
        className="flex h-14 flex-col items-center justify-center gap-0.5 px-2 text-mata/60 transition hover:text-mata"
      >
        <span className="flex h-6 w-6 items-center justify-center rounded-full bg-mata text-[10px] font-semibold text-white">{iniciais(usuario?.nome)}</span>
        <span className="hidden items-center text-xs lg:flex">
          Eu <Icone name="chevron" className="h-3.5 w-3.5" />
        </span>
      </button>
      {aberto && (
        <div className="absolute right-0 top-full z-50 w-64 rounded-lg border border-black/10 bg-white py-2 shadow-lg">
          <div className="flex items-center gap-3 px-4 pb-3">
            <span className="flex h-11 w-11 items-center justify-center rounded-full bg-mata text-sm font-semibold text-white">{iniciais(usuario?.nome)}</span>
            <div className="min-w-0">
              <p className="truncate font-semibold text-mata">{usuario?.nome}</p>
              <p className="truncate text-xs text-mata/55">{usuario?.email}</p>
            </div>
          </div>
          <div className="border-t border-black/10 pt-1">
            <NavLink to="/ajuda" className="flex w-full items-center gap-2 px-4 py-2 text-sm text-mata/75 hover:bg-black/5">
              <span className="flex h-4 w-4 items-center justify-center rounded-full border border-current text-[10px] font-bold">?</span>
              Ajuda e glossário
            </NavLink>
            <button
              type="button"
              onClick={() => {
                logout();
                navigate("/", { replace: true });
              }}
              className="flex w-full items-center gap-2 px-4 py-2 text-sm text-mata/75 hover:bg-black/5"
            >
              <Icone name="logout" className="h-4 w-4" />
              Sair
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

export function DashboardLayout() {
  return (
    <div className="min-h-screen bg-[#f3f2ee] font-body text-mata">
      {/* Barra superior */}
      <header className="sticky top-0 z-40 border-b border-black/10 bg-white">
        <div className="mx-auto flex h-14 max-w-screen-2xl items-center justify-between gap-4 px-4 md:px-6">
          <NavLink to="/dashboard" className="flex items-center gap-2" aria-label="CultivaSerra, início">
            <img src={logo} alt="" className="h-9 w-9 rounded object-contain" />
            <span className="hidden text-base font-semibold text-mata sm:block">CultivaSerra</span>
          </NavLink>

          <div className="flex items-center">
            <nav className="hidden items-center md:flex" aria-label="Menu principal">
              {links.map((link) => (
                <NavLink
                  key={link.to}
                  to={link.to}
                  className={({ isActive }) =>
                    `relative flex h-14 min-w-[84px] flex-col items-center justify-center gap-0.5 px-3 text-xs transition ${
                      isActive ? "text-mata after:absolute after:inset-x-0 after:bottom-0 after:h-0.5 after:bg-mata" : "text-mata/55 hover:text-mata"
                    }`
                  }
                >
                  <Icone name={link.icon} />
                  {link.label}
                </NavLink>
              ))}
            </nav>
            <span className="mx-2 hidden h-8 w-px bg-black/10 md:block" />
            <MenuConta />
          </div>
        </div>
      </header>

      <main className="mx-auto w-full max-w-screen-2xl px-4 md:px-6 pb-24 pt-5 md:pb-10 md:pt-6">
        <Outlet />
      </main>

      {/* Abas inferiores (celular) */}
      <nav
        className="fixed inset-x-0 bottom-0 z-40 grid grid-cols-5 border-t border-black/10 bg-white pb-[env(safe-area-inset-bottom)] md:hidden"
        aria-label="Menu principal"
      >
        {links.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            className={({ isActive }) =>
              `relative flex flex-col items-center gap-0.5 pb-2 pt-2.5 text-[11px] transition ${
                isActive ? "text-mata before:absolute before:inset-x-4 before:top-0 before:h-0.5 before:bg-mata" : "text-mata/50"
              }`
            }
          >
            <Icone name={link.icon} />
            {link.label}
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
