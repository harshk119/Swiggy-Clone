import { Navigate, Outlet } from "react-router-dom";

import { useAuth } from "../../context/AuthContext";
import type { Role } from "../../types/admin";

interface ProtectedRouteProps {
  allowedRole: Role;
}

export default function ProtectedRoute({ allowedRole }: ProtectedRouteProps) {
  const { token, role } = useAuth();

  if (!token || role !== allowedRole) {
    return (
      <Navigate
        to={allowedRole === "OWNER" ? "/owner/login" : "/staff/login"}
        replace
      />
    );
  }

  return <Outlet />;
}
