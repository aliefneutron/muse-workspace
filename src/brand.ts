// Copyright 2026 Alief Neutron. Licensed under Apache-2.0.
export const APP_NAME = "Muse Workspace";
export const APP_OWNER = "Alief Neutron";

export function brandText(text: string): string {
  return text.replaceAll("叠号", APP_NAME).replaceAll("Diehao", APP_NAME);
}

export function workspaceNotice(language: string): string {
  const id = language === "id";
  return `<section class="workspace-notice" aria-label="${id ? "Tentang aplikasi dan VPN" : "About this app and VPN"}">
    <strong>${APP_NAME} · ${APP_OWNER}</strong>
    <p>${id
      ? "Satu VPN untuk semua akun: sambungkan aplikasi VPN Android ke United States, lalu buka akun Muse di sini. Matikan split tunneling atau pastikan aplikasi ini termasuk dalam VPN. Semua akun memakai koneksi dan IP keluar yang sama; sesi login setiap akun tetap terpisah."
      : "One VPN for all accounts: connect your Android VPN app to United States, then open your Muse accounts here. Disable split tunneling or include this app in the VPN. Accounts share the connection and exit IP while keeping separate login sessions."}</p>
    <p>${id
      ? "Aplikasi ini tidak menyediakan server VPN dan tidak memverifikasi lokasi IP. Tidak berafiliasi dengan Meta. Login ulang mungkin diperlukan saat sesi kedaluwarsa."
      : "This app does not provide VPN servers or verify IP location. Not affiliated with Meta. Expired sessions may require signing in again."}</p>
    <small>Copyright 2026 Alief Neutron (modifications). Based on Multi-Agent Account Manager v0.5.0 · Copyright 2026 ldjx7 · Apache-2.0.</small>
  </section>`;
}
