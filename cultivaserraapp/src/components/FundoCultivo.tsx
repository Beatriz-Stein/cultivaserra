// Ilustração decorativa (transparente) de lavoura na serra: ramo de café no canto e fileiras de plantio na encosta.

const folhasDoRamo = [
  { x: 548, y: 70, angulo: -35 },
  { x: 588, y: 96, angulo: 30 },
  { x: 512, y: 132, angulo: -50 },
  { x: 556, y: 160, angulo: 20 },
  { x: 470, y: 192, angulo: -40 },
  { x: 512, y: 222, angulo: 35 },
];

const frutos = [
  { x: 536, y: 104 },
  { x: 546, y: 112 },
  { x: 530, y: 116 },
  { x: 496, y: 178 },
  { x: 506, y: 186 },
];

function Muda({ x, y, escala }: { x: number; y: number; escala: number }) {
  return (
    <g transform={`translate(${x} ${y}) scale(${escala})`}>
      <path d="M0 0V-16" />
      <path d="M0-10C-5-15-10-15-13-11C-9-8-4-8 0-10Z" />
      <path d="M0-13C5-19 10-19 14-15C10-12 5-12 0-13Z" />
    </g>
  );
}

export function FundoCultivo({ className = "" }: { className?: string }) {
  return (
    <div className={`pointer-events-none absolute inset-0 overflow-hidden ${className}`} aria-hidden="true">
      {/* Ramo de café no canto superior */}
      <svg className="absolute -right-10 -top-6 h-[280px] w-[300px] text-mata opacity-[0.09]" viewBox="400 0 240 280">
        <path d="M640 0C590 70 560 150 450 270" fill="none" stroke="currentColor" strokeWidth="4" strokeLinecap="round" />
        {folhasDoRamo.map((folha) => (
          <ellipse
            key={`${folha.x}-${folha.y}`}
            cx={folha.x}
            cy={folha.y}
            rx="30"
            ry="11"
            fill="currentColor"
            transform={`rotate(${folha.angulo} ${folha.x} ${folha.y})`}
          />
        ))}
        {frutos.map((fruto) => (
          <circle key={`${fruto.x}-${fruto.y}`} cx={fruto.x} cy={fruto.y} r="5.5" className="fill-terra" />
        ))}
      </svg>

      {/* Encosta com fileiras de plantio */}
      <svg className="absolute inset-x-0 bottom-0 h-[220px] w-full" viewBox="0 0 1440 220" preserveAspectRatio="xMidYMax slice">
        <path className="fill-mata/[0.05]" d="M0 110 180 60 340 95 520 40 700 100 900 55 1080 105 1260 65 1440 90V220H0Z" />
        <path className="fill-folha/[0.08]" d="M0 160C300 115 620 112 900 140S1260 175 1440 140V220H0Z" />
        <g className="stroke-mata/[0.10]" fill="none" strokeWidth="1.6" strokeLinecap="round">
          {[0, 1, 2, 3].map((linha) => (
            <path key={linha} d={`M-20 ${178 + linha * 11}C320 ${134 + linha * 11} 640 ${131 + linha * 11} 920 ${158 + linha * 11}S1270 ${192 + linha * 11} 1460 ${158 + linha * 11}`} />
          ))}
        </g>
        <g className="fill-folha/[0.14] stroke-mata/[0.12]" strokeWidth="1.4" strokeLinecap="round">
          {Array.from({ length: 18 }, (_, indice) => {
            const x = 40 + indice * 80;
            const y = 172 - Math.sin((indice / 17) * Math.PI) * 26 + (indice > 11 ? (indice - 11) * 2 : 0);
            return <Muda key={indice} x={x} y={y} escala={0.9 + (indice % 3) * 0.15} />;
          })}
        </g>
      </svg>
    </div>
  );
}
