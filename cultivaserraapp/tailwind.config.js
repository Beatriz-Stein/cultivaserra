/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{ts,tsx}"],
  theme: {
    extend: {
      colors: {
        terra: "#7a4b2b",
        folha: "#6c9a3b",
        mata: "#294b29",
        neblina: "#f4ecd8",
        cafe: "#4f3522",
      },
      fontFamily: {
        display: ["Fraunces", "Georgia", "serif"],
        body: ["Inter", "system-ui", "sans-serif"],
      },
      backgroundImage: {
        serra:
          "radial-gradient(circle at top left, rgba(108,154,59,0.22), transparent 34%), linear-gradient(135deg, rgba(244,236,216,0.96), rgba(244,236,216,0.88))",
      },
      keyframes: {
        subir: { from: { opacity: "0", transform: "translateY(16px)" }, to: { opacity: "1", transform: "translateY(0)" } },
        aproximar: { from: { transform: "scale(1.1)" }, to: { transform: "scale(1)" } },
        progresso: { from: { width: "0%" }, to: { width: "100%" } },
      },
      animation: {
        subir: "subir 0.7s ease-out both",
        aproximar: "aproximar 7s ease-out both",
        progresso: "progresso linear both",
      },
      boxShadow: {
        card: "0 20px 45px rgba(41, 75, 41, 0.12)",
      },
    },
  },
  plugins: [],
};
