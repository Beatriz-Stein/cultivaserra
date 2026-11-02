import fotoAipim from "../images/culturas/aipim.jpg";
import fotoAlface from "../images/culturas/alface.jpg";
import fotoBananaDaTerra from "../images/culturas/banana-da-terra.jpg";
import fotoBananaMaca from "../images/culturas/banana-maca.jpg";
import fotoBananaNanica from "../images/culturas/banana-nanica.jpg";
import fotoBananaPrata from "../images/culturas/banana-prata.jpg";
import fotoBrassicas from "../images/culturas/brassicas.jpg";
import fotoCafe from "../images/culturas/cafe.jpg";
import fotoCana from "../images/culturas/cana.jpg";
import fotoCobertura from "../images/culturas/cobertura.jpg";
import fotoFeijao from "../images/culturas/feijao.jpg";
import fotoGengibre from "../images/culturas/gengibre.jpg";
import fotoInhame from "../images/culturas/inhame.jpg";
import fotoMilho from "../images/culturas/milho.jpg";
import fotoPimenta from "../images/culturas/pimenta-do-reino.jpg";
import fotoTomate from "../images/culturas/tomate.jpg";

export function normalizar(texto?: string) {
  return (texto ?? "").normalize("NFD").replace(/\p{M}/gu, "").toLowerCase();
}

// Fotos: Unsplash (licença livre). A chave é um trecho do nome da cultura, sem acento;
// as variedades vêm antes da chave genérica ("banana") porque vale a primeira que bater.
const fotosPorCultura: Array<[string, string]> = [
  ["cafe", fotoCafe],
  ["milho", fotoMilho],
  ["feijao", fotoFeijao],
  ["tomate", fotoTomate],
  ["alface", fotoAlface],
  ["brassica", fotoBrassicas],
  ["adubacao verde", fotoCobertura],
  ["cobertura", fotoCobertura],
  ["banana-prata", fotoBananaPrata],
  ["banana-nanica", fotoBananaNanica],
  ["banana-maca", fotoBananaMaca],
  ["banana-da-terra", fotoBananaDaTerra],
  ["banana", fotoBananaPrata],
  ["gengibre", fotoGengibre],
  ["pimenta-do-reino", fotoPimenta],
  ["cana", fotoCana],
  ["aipim", fotoAipim],
  ["mandioca", fotoAipim],
  ["inhame", fotoInhame],
];

/** Foto da cultura pelo nome; undefined quando não há foto (a tela usa o fundo verde). */
export function fotoDaCultura(nome?: string) {
  const nomeNormalizado = normalizar(nome);
  return fotosPorCultura.find(([chave]) => nomeNormalizado.includes(chave))?.[1];
}
