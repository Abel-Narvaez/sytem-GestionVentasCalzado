export interface AuthRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  token: string;
}

export interface UsuarioToken {
  sub: string;       // username
  role: string;      // ADMIN o VENDEDOR
  exp: number;       // expiración
}

