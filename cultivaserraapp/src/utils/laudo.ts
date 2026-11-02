import { reduzirFoto } from "./propriedades";

/** Tipos que o campo de arquivo oferece: o PDF do laboratório ou uma foto (no celular abre a câmera ou a galeria). */
export const tiposDeLaudo = "application/pdf,.pdf,image/*";

// Foto do laudo: mais resolução que a da propriedade, para os números pequenos da tabela continuarem legíveis.
const LADO_MAXIMO_LAUDO = 2200;
const QUALIDADE_LAUDO = 0.85;

/**
 * Prepara o laudo para envio. PDF vai como está; foto vira JPEG reduzido (cerca de 300 a 600 KB
 * em vez dos 3 a 8 MB de uma foto de celular), o que economiza internet no campo.
 */
export async function prepararLaudo(arquivo: File): Promise<File> {
  const ehPdf = arquivo.type === "application/pdf" || arquivo.name.toLowerCase().endsWith(".pdf");
  if (ehPdf) return arquivo;
  if (!arquivo.type.startsWith("image/")) {
    throw new Error("Envie o laudo em PDF ou uma foto.");
  }
  const reduzida = await reduzirFoto(arquivo, LADO_MAXIMO_LAUDO, QUALIDADE_LAUDO);
  const conteudo = await (await fetch(reduzida)).blob();
  return new File([conteudo], "laudo.jpg", { type: "image/jpeg" });
}
