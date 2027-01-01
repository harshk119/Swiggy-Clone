import { Routes, Route } from "react-router-dom";
import Home from "./pages/customer/Home/index";
import Search from "./pages/customer/Search/index";
import Help from "./pages/customer/Help/index";
import StaffLogin from "./pages/admin/StaffLogin";
import ProtectedRoute from "./components/common/ProtectedRoute";
import AdminLayout from "./components/admin/AdminLayout";
import Restaurants from "./pages/admin/Restaurants";
import Partners from "./pages/admin/Partners";
import Users from "./pages/admin/Users";
import Owners from "./pages/admin/Owners";
import OwnerLogin from "./pages/owner/OwnerLogin";
import OwnerRegister from "./pages/owner/OwnerRegister";
import OwnerLayout from "./components/owner/OwnerLayout";
import MyRestaurant from "./pages/owner/MyRestaurant";
import Menu from "./pages/owner/Menu";
import { Navigate } from "react-router-dom";
function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/search" element={<Search />} />
      <Route path="/help" element={<Help />} />

      <Route path="/staff/login" element={<StaffLogin />} />
      <Route path="/owner/login" element={<OwnerLogin />} />
      <Route path="/owner/register" element={<OwnerRegister />} />

      <Route element={<ProtectedRoute allowedRole="ADMIN" />}>
        <Route path="/admin" element={<AdminLayout />}>
          <Route index element={<Navigate to="restaurants" replace />} />
          <Route path="restaurants" element={<Restaurants />} />
          <Route path="partners" element={<Partners />} />
          <Route path="users" element={<Users />} />
          <Route path="owners" element={<Owners />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute allowedRole="OWNER" />}>
        <Route path="/owner" element={<OwnerLayout />}>
          <Route index element={<Navigate to="restaurant" replace />} />
          <Route path="restaurant" element={<MyRestaurant />} />
          <Route path="menu" element={<Menu />} />
        </Route>
      </Route>
    </Routes>
  );
}

export default App;
