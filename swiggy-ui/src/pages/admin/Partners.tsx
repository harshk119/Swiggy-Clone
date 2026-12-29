import { useState } from "react";
import type { FormEvent } from "react";

import {
  Box,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Button,
  Snackbar,
  Alert,
} from "@mui/material";

import {
  getPartners,
  createPartner,
  updatePartner,
  blockPartner,
  unblockPartner,
} from "../../api/adminApi";

import type { Partner } from "../../types/admin";

import type { Column } from "../../components/common/DataTable";
import AccountManagement from "../../components/admin/AccountManagement";

const emptyForm = {
  name: "",
  email: "",
  phone: "",
  vehicleNumber: "",
  password: "",
};

export default function Partners() {
  const [dialogOpen, setDialogOpen] = useState(false);

  const [selectedPartner, setSelectedPartner] = useState<Partner | null>(null);

  const [form, setForm] = useState(emptyForm);
  const [saving, setSaving] = useState(false);
  const [refresh, setRefresh] = useState(0);

  const [notification, setNotification] = useState<{
    message: string;
    severity: "success" | "error";
  } | null>(null);

  // Open Add Partner dialog
  function handleAdd() {
    setSelectedPartner(null);
    setForm(emptyForm);
    setDialogOpen(true);
  }

  // Open Edit Partner dialog
  function handleEdit(partner: Partner) {
    setSelectedPartner(partner);

    setForm({
      name: partner.name,
      email: partner.email,
      phone: partner.phone,
      vehicleNumber: partner.vehicleNumber,
      password: "",
    });

    setDialogOpen(true);
  }

  function handleClose() {
    setDialogOpen(false);
    setSelectedPartner(null);
    setForm(emptyForm);
  }

  // Update form field
  function handleChange(field: keyof typeof emptyForm, value: string) {
    setForm((previous) => ({
      ...previous,
      [field]: value,
    }));
  }

  // Create or update delivery partner
  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    setSaving(true);

    const data = {
      name: form.name.trim(),
      email: form.email.trim(),
      phone: form.phone.trim(),
      vehicleNumber: form.vehicleNumber.trim(),
    };

    try {
      if (selectedPartner) {
        await updatePartner(selectedPartner.partnerId, data);
      } else {
        await createPartner({
          ...data,
          password: form.password,
        });
      }

      setNotification({
        message: selectedPartner
          ? "Partner updated successfully"
          : "Partner created successfully",
        severity: "success",
      });

      handleClose();

      setRefresh((previous) => previous + 1);
    } catch (err) {
      setNotification({
        message: err instanceof Error ? err.message : "Failed to save partner",
        severity: "error",
      });
    } finally {
      setSaving(false);
    }
  }

  const columns: Column<Partner>[] = [
    {
      header: "ID",
      render: (row) => row.partnerId,
    },
    {
      header: "Name",
      render: (row) => row.name,
    },
    {
      header: "Email",
      render: (row) => row.email,
    },
    {
      header: "Phone",
      render: (row) => row.phone,
    },
    {
      header: "Vehicle Number",
      render: (row) => row.vehicleNumber,
    },
    {
      header: "Available",
      render: (row) => (row.available ? "Yes" : "No"),
    },
    {
      header: "Created At",
      render: (row) => new Date(row.createdAt).toLocaleDateString("en-IN"),
    },
  ];

  return (
    <Box>
      <AccountManagement<Partner>
        title="Delivery Partners"
        columns={columns}
        getRowId={(row) => row.partnerId}
        fetchAccounts={getPartners}
        blockAccount={blockPartner}
        unblockAccount={unblockPartner}
        onAdd={handleAdd}
        onEdit={handleEdit}
        refreshKey={refresh}
      />

      {/* Add / Edit Partner Dialog */}
      <Dialog
        open={dialogOpen}
        onClose={saving ? undefined : handleClose}
        disableEscapeKeyDown={saving}
        fullWidth
        maxWidth="sm"
      >
        <Box component="form" onSubmit={handleSubmit}>
          <DialogTitle>
            {selectedPartner ? "Edit Delivery Partner" : "Add Delivery Partner"}
          </DialogTitle>

          <DialogContent>
            <TextField
              label="Name"
              value={form.name}
              onChange={(event) => handleChange("name", event.target.value)}
              required
              fullWidth
              margin="normal"
              disabled={saving}
            />

            <TextField
              label="Email"
              type="email"
              value={form.email}
              onChange={(event) => handleChange("email", event.target.value)}
              required
              fullWidth
              margin="normal"
              disabled={saving}
            />

            <TextField
              label="Phone Number"
              type="tel"
              value={form.phone}
              onChange={(event) => handleChange("phone", event.target.value)}
              slotProps={{
                htmlInput: {
                  pattern: "[0-9]{10}",
                  maxLength: 10,
                },
              }}
              helperText="Enter a 10-digit phone number"
              required
              fullWidth
              margin="normal"
              disabled={saving}
            />

            <TextField
              label="Vehicle Number"
              value={form.vehicleNumber}
              onChange={(event) =>
                handleChange("vehicleNumber", event.target.value.toUpperCase())
              }
              required
              fullWidth
              margin="normal"
              disabled={saving}
            />

            {!selectedPartner && (
              <TextField
                label="Password"
                type="password"
                value={form.password}
                onChange={(event) =>
                  handleChange("password", event.target.value)
                }
                slotProps={{
                  htmlInput: {
                    minLength: 8,
                  },
                }}
                autoComplete="new-password"
                helperText="Minimum 8 characters"
                required
                fullWidth
                margin="normal"
                disabled={saving}
              />
            )}
          </DialogContent>

          <DialogActions>
            <Button onClick={handleClose} disabled={saving}>
              Cancel
            </Button>

            <Button type="submit" variant="contained" disabled={saving}>
              {saving
                ? "Saving..."
                : selectedPartner
                  ? "Update"
                  : "Create Partner"}
            </Button>
          </DialogActions>
        </Box>
      </Dialog>

      <Snackbar
        open={notification !== null}
        autoHideDuration={4000}
        onClose={() => setNotification(null)}
        anchorOrigin={{
          vertical: "bottom",
          horizontal: "right",
        }}
      >
        <Alert
          severity={notification?.severity || "success"}
          onClose={() => setNotification(null)}
          variant="filled"
        >
          {notification?.message}
        </Alert>
      </Snackbar>
    </Box>
  );
}
