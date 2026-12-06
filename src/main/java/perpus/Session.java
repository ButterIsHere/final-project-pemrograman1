package perpus;

/** Pengguna yang sedang login (pengganti variabel static IDUserAktif/HakAksesUserAktif di modul). */
public record Session(int idAkun, String username, String nama, String role, Integer idAnggota) {
    public boolean isStaff() { return role.equals("ADMIN") || role.equals("PETUGAS"); }
    public boolean isAdmin() { return role.equals("ADMIN"); }
}
