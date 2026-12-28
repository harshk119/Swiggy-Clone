import { createContext, useContext } from "react";
import type { Role, LoginResponse } from "../types/admin";

interface AuthContextType {
  token: string | null;
  role: Role | null;
  name: string | null;
  login: (data: LoginResponse) => void;
  logout: () => void;
}

export const AuthContext = createContext<AuthContextType | undefined>(
  undefined,
);

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("useAuth must be used inside AuthProvider");
  }

  return context;
}
