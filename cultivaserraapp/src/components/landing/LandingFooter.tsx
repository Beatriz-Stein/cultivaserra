import { Link } from "react-router-dom";

export function LandingFooter() {
  return (
    <footer className="bg-cafe px-4 py-10 text-neblina lg:px-6">
      <div className="mx-auto flex max-w-7xl flex-col gap-6 md:flex-row md:items-center md:justify-between">
        <div>
          <div className="flex items-center gap-3">
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-neblina text-lg font-bold text-mata shadow-card">
              CS
            </div>
            <div>
              <p className="font-display text-xl font-semibold text-white">CultivaSerra</p>
              <p className="text-xs uppercase tracking-[0.24em] text-neblina/70">agricultura serrana</p>
            </div>
          </div>
          <p className="mt-4 max-w-xl text-sm leading-6 text-neblina/75">
            Tecnologia para o planejamento agricola e sustentabilidade do solo.
          </p>
        </div>
        <div className="text-sm text-neblina/75 md:text-right">
          <p>CultivaSerra - {new Date().getFullYear()}</p>
          <Link className="mt-2 inline-block font-semibold text-white" to="/login">
            Acessar sistema
          </Link>
        </div>
      </div>
    </footer>
  );
}
