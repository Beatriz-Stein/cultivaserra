import fotoColheita from "../images/login-colheita.jpg";
import fotoPlantar from "../images/login-plantar.jpg";
import fotoSolo from "../images/login-solo.jpg";
import fotoTalhoes from "../images/login-talhoes.jpg";
import { Carrossel, type Slide } from "./Carrossel";

// Fotos: Unsplash (licença livre). Usadas no login e no cadastro.
const slides: Slide[] = [
  {
    foto: fotoPlantar,
    alt: "Lavoura de milho no pé da serra",
    etiqueta: "CultivaSerra",
    titulo: "Feito para a agricultura da serra",
    texto: "Propriedade, talhões e plantios organizados num só lugar, no computador ou no celular.",
  },
  {
    foto: fotoSolo,
    alt: "Mão segurando um punhado de terra escura",
    etiqueta: "Análise de solo",
    titulo: "Entenda o seu solo sem complicação",
    texto: "Envie o laudo em PDF e veja, em palavras simples, o que está bom e o que precisa corrigir.",
  },
  {
    foto: fotoTalhoes,
    alt: "Canteiros de couve e repolho vistos de cima",
    etiqueta: "Avisos",
    titulo: "Saiba o que fazer em cada talhão",
    texto: "Calagem, análise vencida e colheita chegando aparecem logo na tela inicial.",
  },
  {
    foto: fotoColheita,
    alt: "Mãos colhendo alfaces na horta",
    etiqueta: "O que plantar",
    titulo: "Descubra o que plantar em seguida",
    texto: "Sugestões de cultivo com base no solo, na altitude e no que já foi plantado, sempre com a explicação.",
  },
];

export function CarrosselAcesso({ className = "" }: { className?: string }) {
  return <Carrossel slides={slides} rotulo="Conheça o CultivaSerra" className={className} />;
}
