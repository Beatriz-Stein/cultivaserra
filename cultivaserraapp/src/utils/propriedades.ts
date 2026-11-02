import fotoBananal from "../images/propriedades/bananal.jpg";
import fotoCafe from "../images/propriedades/cafe.jpg";
import fotoCafezal from "../images/propriedades/cafezal.jpg";
import fotoHorta from "../images/propriedades/horta.jpg";
import fotoLavoura from "../images/propriedades/lavoura.jpg";
import fotoVale from "../images/propriedades/pasto.jpg";

// Fotos: Unsplash (licença livre). A chave fica salva na propriedade como "sugerida:<chave>".
export const fotosSugeridas = [
  { chave: "cafezal", rotulo: "Cafezal na encosta", foto: fotoCafezal },
  { chave: "cafe", rotulo: "Pé de café", foto: fotoCafe },
  { chave: "lavoura", rotulo: "Lavoura na serra", foto: fotoLavoura },
  { chave: "horta", rotulo: "Horta", foto: fotoHorta },
  { chave: "bananal", rotulo: "Bananal", foto: fotoBananal },
  { chave: "vale", rotulo: "Vale verde", foto: fotoVale },
];

/** Endereço da imagem para mostrar na tela; undefined quando a propriedade não tem foto. */
export function fotoDaPropriedade(foto?: string | null) {
  if (!foto) return undefined;
  if (foto.startsWith("sugerida:")) return fotosSugeridas.find((item) => `sugerida:${item.chave}` === foto)?.foto;
  if (foto.startsWith("data:image/")) return foto;
  return undefined;
}

/**
 * Reduz a foto escolhida pelo produtor antes de enviar (fotos de celular passam de 5 MB).
 * Padrão: JPEG de até 1280 px no lado maior, em geral entre 150 e 300 KB.
 */
export function reduzirFoto(arquivo: File, ladoMaximo = 1280, qualidade = 0.8): Promise<string> {
  return new Promise((resolve, reject) => {
    if (!arquivo.type.startsWith("image/")) {
      reject(new Error("Escolha um arquivo de imagem (foto)."));
      return;
    }
    const endereco = URL.createObjectURL(arquivo);
    const imagem = new Image();
    imagem.onload = () => {
      const escala = Math.min(1, ladoMaximo / Math.max(imagem.width, imagem.height));
      const canvas = document.createElement("canvas");
      canvas.width = Math.round(imagem.width * escala);
      canvas.height = Math.round(imagem.height * escala);
      canvas.getContext("2d")?.drawImage(imagem, 0, 0, canvas.width, canvas.height);
      URL.revokeObjectURL(endereco);
      resolve(canvas.toDataURL("image/jpeg", qualidade));
    };
    imagem.onerror = () => {
      URL.revokeObjectURL(endereco);
      reject(new Error("Não foi possível abrir essa foto. Tente outra."));
    };
    imagem.src = endereco;
  });
}
