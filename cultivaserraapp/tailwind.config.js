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
        display: ["Georgia", "serif"],
        body: ["Trebuchet MS", "sans-serif"],
      },
      backgroundImage: {
        serra:
          "radial-gradient(circle at top left, rgba(108,154,59,0.22), transparent 34%), linear-gradient(135deg, rgba(244,236,216,0.96), rgba(244,236,216,0.88))",
      },
      boxShadow: {
        card: "0 20px 45px rgba(41, 75, 41, 0.12)",
      },
    },
  },
  plugins: [],
};
