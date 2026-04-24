import { NavLink, Outlet } from "react-router-dom";
import { LogoMark } from "../assets/logo-mark";
import { useAuth } from "../hooks/useAuth";

const links = [
  { to: "/", label: "Dashboard" },
  { to: "/propriedades", label: "Propriedades" },
  { to: "/culturas", label: "Culturas" },
  { to: "/plantios", label: "Plantios" },
  { to: "/recomendacoes", label: "Recomendações" },
];

export function DashboardLayout() {
  const { usuario, logout } = useAuth();

  return (
    <div className="min-h-screen bg-serra font-body text-mata">
      <div className="mx-auto flex min-h-screen max-w-7xl gap-6 px-4 py-6 lg:px-6">
        <aside className="hidden w-72 rounded-[2rem] bg-mata p-6 text-neblina shadow-card lg:block">
          <LogoMark />
          <p className="mt-8 text-sm leading-6 text-neblina/75">
            Plataforma para organizar propriedades, talhões, análises e recomendações agrícolas da serra capixaba.
          </p>
          <nav className="mt-8 flex flex-col gap-2">
            {links.map((link) => (
              <NavLink
                key={link.to}
                to={link.to}
                className={({ isActive }) =>
                  `rounded-2xl px-4 py-3 text-sm transition ${
                    isActive ? "bg-folha text-white" : "bg-white/5 text-neblina/80 hover:bg-white/10"
                  }`
                }
              >
                {link.label}
              </NavLink>
            ))}
          </nav>
        </aside>
        <div className="flex-1">
          <header className="mb-6 flex flex-col gap-4 rounded-[2rem] bg-white/85 p-6 shadow-card md:flex-row md:items-center md:justify-between">
            <div>
              <p className="text-sm uppercase tracking-[0.22em] text-terra">CultivaSerra</p>
              <h2 className="font-display text-2xl text-mata">Bem-vindo, {usuario?.nome}</h2>
            </div>
            <button
              onClick={logout}
              className="rounded-full bg-terra px-5 py-3 text-sm font-semibold text-white transition hover:bg-cafe"
            >
              Sair
            </button>
          </header>
          <main className="rounded-[2rem] bg-white/80 p-6 shadow-card">
            <Outlet />
          </main>
        </div>
      </div>
    </div>
  );
}
