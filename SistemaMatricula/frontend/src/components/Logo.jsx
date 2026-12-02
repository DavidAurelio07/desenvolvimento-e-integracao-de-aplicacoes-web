import { APP_NOME_INICIO, APP_NOME_DESTAQUE } from "../config/app";

// Marca do app: o "Já" aparece como se tivesse sido passado o marca-texto.
export default function Logo({ grande = false }) {
  return (
    <span className={grande ? "logo logo-grande" : "logo"}>
      {APP_NOME_INICIO}
      <mark>{APP_NOME_DESTAQUE}</mark>
    </span>
  );
}
