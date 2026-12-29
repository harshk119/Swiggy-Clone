import { Routes, Route } from "react-router-dom";
import Home from "./pages/customer/Home/index";
import Search from "./pages/customer/Search/index";
import Help from "./pages/customer/Help/index";
import StaffLogin from "./pages/admin/StaffLogin";
import ProtectedRoute from "./components/common/ProtectedRoute";
import AdminLayout from "./components/admin/AdminLayout";
import { Navigate } from "react-router-dom";
function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/search" element={<Search />} />
      <Route path="/help" element={<Help />} />
      <Route path="/staff/login" element={<StaffLogin />} />

      <Route path="/staff/login" element={<StaffLogin />} />

      <Route element={<ProtectedRoute allowedRole="ADMIN" />}>
        <Route path="/admin" element={<AdminLayout />}>
          <Route index element={<Navigate to="restaurants" replace />} />

          <Route path="restaurants" element={<h1>Restaurants Dashboard</h1>} />

          <Route
            path="partners"
            element={<h1>Delivery Partners Dashboard</h1>}
          />

          <Route path="users" element={<h1>Users Dashboard</h1>} />

          <Route path="owners" element={<h1>Restaurant Owners Dashboard</h1>} />
        </Route>
      </Route>
    </Routes>
  );
}

export default App;
