import { useState } from "react";
import {
  Box,
  AppBar,
  Toolbar,
  Drawer,
  Typography,
  Button,
  List,
  ListItemButton,
  ListItemText,
  Divider,
} from "@mui/material";

import { Outlet, useNavigate, useLocation } from "react-router-dom";

import { useAuth } from "../../context/AuthContext";

const drawerWidth = 240;

const menuItems = [
  { label: "Restaurants", path: "/admin/restaurants" },
  { label: "Delivery Partners", path: "/admin/partners" },
  { label: "Users", path: "/admin/users" },
  { label: "Restaurant Owners", path: "/admin/owners" },
];

export default function AdminLayout() {
  const { name, logout } = useAuth();

  const navigate = useNavigate();
  const location = useLocation();

  const [mobileOpen, setMobileOpen] = useState(false);

  function handleLogout() {
    logout();
    navigate("/staff/login", { replace: true });
  }

  const sidebar = (
    <>
      <Box sx={{ p: 3 }}>
        <Typography variant="h5" fontWeight={700} color="primary.main">
          Admin Panel
        </Typography>
      </Box>

      <Divider />

      <List sx={{ px: 1 }}>
        {menuItems.map((item) => (
          <ListItemButton
            key={item.path}
            selected={location.pathname === item.path}
            onClick={() => {
              navigate(item.path);
              setMobileOpen(false);
            }}
            sx={{
              borderRadius: 2,
              mb: 1,
            }}
          >
            <ListItemText primary={item.label} />
          </ListItemButton>
        ))}
      </List>
    </>
  );

  return (
    <Box sx={{ display: "flex", minHeight: "100vh" }}>
      <AppBar
        position="fixed"
        color="inherit"
        elevation={1}
        sx={{
          width: {
            md: `calc(100% - ${drawerWidth}px)`,
          },
          ml: {
            md: `${drawerWidth}px`,
          },
        }}
      >
        <Toolbar>
          <Button
            onClick={() => setMobileOpen(true)}
            sx={{
              display: { xs: "inline-flex", md: "none" },
              mr: 2,
            }}
          >
            Menu
          </Button>

          <Typography sx={{ flexGrow: 1 }}>Welcome, {name}</Typography>

          <Button variant="outlined" color="error" onClick={handleLogout}>
            Logout
          </Button>
        </Toolbar>
      </AppBar>

      <Box
        component="nav"
        sx={{
          width: { md: drawerWidth },
          flexShrink: { md: 0 },
        }}
      >
        <Drawer
          variant="temporary"
          open={mobileOpen}
          onClose={() => setMobileOpen(false)}
          sx={{
            display: { xs: "block", md: "none" },
            "& .MuiDrawer-paper": {
              width: drawerWidth,
            },
          }}
        >
          {sidebar}
        </Drawer>

        <Drawer
          variant="permanent"
          sx={{
            display: { xs: "none", md: "block" },
            "& .MuiDrawer-paper": {
              width: drawerWidth,
              boxSizing: "border-box",
            },
          }}
          open
        >
          {sidebar}
        </Drawer>
      </Box>

      <Box
        component="main"
        sx={{
          flexGrow: 1,
          minWidth: 0,
          backgroundColor: "#f5f6f8",
          minHeight: "100vh",
          p: { xs: 2, md: 3 },
        }}
      >
        <Toolbar />

        <Outlet />
      </Box>
    </Box>
  );
}
