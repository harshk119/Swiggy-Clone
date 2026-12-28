import { useState } from "react";
import type { ReactNode } from "react";

import { AuthContext } from "./AuthContext";
import type { Role, LoginResponse } from "../types/admin";

export default function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() =>
    localStorage.getItem("staffToken"),
  );

  const [role, setRole] = useState<Role | null>(
    () => localStorage.getItem("staffRole") as Role | null,
  );

  const [name, setName] = useState<string | null>(() =>
    localStorage.getItem("staffName"),
  );

  function login(data: LoginResponse) {
    localStorage.setItem("staffToken", data.token);
    localStorage.setItem("staffRole", data.role);
    localStorage.setItem("staffName", data.name);

    setToken(data.token);
    setRole(data.role);
    setName(data.name);
  }

  function logout() {
    localStorage.removeItem("staffToken");
    localStorage.removeItem("staffRole");
    localStorage.removeItem("staffName");

    setToken(null);
    setRole(null);
    setName(null);
  }

  return (
    <AuthContext.Provider value={{ token, role, name, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}
