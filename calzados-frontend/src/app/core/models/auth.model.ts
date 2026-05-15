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

export interface RegisterRequest {
  username: string;
  password: string;
  role: 'ADMIN' | 'VENDEDOR';
}

export interface CambiarPasswordRequest {
  usernameTarget: string;
  nuevaPassword: string;
}