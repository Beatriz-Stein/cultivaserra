import { Link } from "react-router-dom";
import logoCultivaSerra from "../../images/logo_cultivaserra.png";
import { navItems } from "./LandingData";

export function LandingHeader() {
  return (
    <header className="sticky top-0 z-30 border-b border-mata/10 bg-neblina/95 backdrop-blur">
      <div className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-4 lg:px-6">
        <Link className="flex items-center" to="/" aria-label="Ir para a pagina inicial">
          <img
            src={logoCultivaSerra}
            alt="CultivaSerra"
            className="h-[75px] w-auto rounded-2xl object-contain md:h-[83px] lg:h-[91px]"
          />
        </Link>
        <nav className="hidden items-center gap-5 text-sm font-semibold text-mata/75 lg:flex">
          {navItems.map((item) => (
            <a
              key={item.href}
              className="relative py-1 transition hover:text-mata after:absolute after:inset-x-0 after:-bottom-0.5 after:h-0.5 after:origin-left after:scale-x-0 after:rounded-full after:bg-folha after:transition-transform after:duration-300 hover:after:scale-x-100"
              href={item.href}
            >
              {item.label}
            </a>
          ))}
        </nav>
        <Link className="rounded-full bg-mata px-5 py-3 text-sm font-semibold text-white transition hover:bg-cafe" to="/login">
          Acessar sistema
        </Link>
      </div>
    </header>
  );
}
