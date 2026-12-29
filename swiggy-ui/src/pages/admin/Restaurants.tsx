import { useEffect, useState } from "react";

import {
  Box,
  Typography,
  TextField,
  MenuItem,
  Button,
  Stack,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Snackbar,
  Alert,
} from "@mui/material";

import {
  getRestaurants,
  approveRestaurant,
  rejectRestaurant,
  blockRestaurant,
  unblockRestaurant,
} from "../../api/adminApi";

import type { AdminRestaurant, ApprovalStatus } from "../../types/admin";

import DataTable from "../../components/common/DataTable";
import type { Column } from "../../components/common/DataTable";

import StatusChip from "../../components/common/StatusChip";
import ConfirmDialog from "../../components/common/ConfirmDialog";
import useDebounce from "../../hooks/useDebounce";

type ActionType = "approve" | "block" | "unblock";

export default function Restaurants() {
  const [rows, setRows] = useState<AdminRestaurant[]>([]);

  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [totalItems, setTotalItems] = useState(0);

  const [search, setSearch] = useState("");

  const [status, setStatus] = useState<ApprovalStatus | "">("");

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const [refresh, setRefresh] = useState(0);

  const debouncedSearch = useDebounce(search, 400);

  // Selected restaurant and action
  const [selected, setSelected] = useState<AdminRestaurant | null>(null);

  const [action, setAction] = useState<ActionType | null>(null);

  const [rejectOpen, setRejectOpen] = useState(false);
  const [reason, setReason] = useState("");

  const [actionLoading, setActionLoading] = useState(false);

  // Success and error notifications
  const [notification, setNotification] = useState<{
    message: string;
    severity: "success" | "error";
  } | null>(null);

  // Fetch restaurants
  useEffect(() => {
    let ignore = false;

    async function fetchRestaurants() {
      setLoading(true);
      setError("");

      try {
        const response = await getRestaurants({
          page,
          size: pageSize,
          search: debouncedSearch,
          status: status || undefined,
        });

        if (ignore) return;

        // Return to a valid page if the current page is empty
        if (page > 0 && page >= response.totalPages) {
          setPage(Math.max(0, response.totalPages - 1));
          return;
        }

        setRows(response.items);
        setTotalItems(response.totalItems);
      } catch (err) {
        if (ignore) return;

        setError(
          err instanceof Error ? err.message : "Failed to load restaurants",
        );

        setRows([]);
        setTotalItems(0);
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    }

    fetchRestaurants();

    return () => {
      ignore = true;
    };
  }, [page, pageSize, debouncedSearch, status, refresh]);

  // Open confirmation dialog
  function openAction(restaurant: AdminRestaurant, actionType: ActionType) {
    setSelected(restaurant);
    setAction(actionType);
  }

  function closeAction() {
    setSelected(null);
    setAction(null);
  }

  // Approve, block or unblock
  async function handleAction() {
    if (!selected || !action) return;

    setActionLoading(true);

    try {
      const id = selected.restaurantId;

      switch (action) {
        case "approve":
          await approveRestaurant(id);
          break;

        case "block":
          await blockRestaurant(id);
          break;

        case "unblock":
          await unblockRestaurant(id);
          break;
      }

      setNotification({
        message: "Restaurant updated successfully",
        severity: "success",
      });

      closeAction();
      setRefresh((previous) => previous + 1);
    } catch (err) {
      setNotification({
        message: err instanceof Error ? err.message : "Operation failed",
        severity: "error",
      });
    } finally {
      setActionLoading(false);
    }
  }

  function openReject(restaurant: AdminRestaurant) {
    setSelected(restaurant);
    setReason("");
    setRejectOpen(true);
  }

  function closeReject() {
    setRejectOpen(false);
    setSelected(null);
    setReason("");
  }

  // Reject restaurant with a reason
  async function handleReject() {
    if (!selected || !reason.trim()) return;

    setActionLoading(true);

    try {
      await rejectRestaurant(selected.restaurantId, reason.trim());

      setNotification({
        message: "Restaurant rejected successfully",
        severity: "success",
      });

      closeReject();
      setRefresh((previous) => previous + 1);
    } catch (err) {
      setNotification({
        message:
          err instanceof Error ? err.message : "Failed to reject restaurant",
        severity: "error",
      });
    } finally {
      setActionLoading(false);
    }
  }

  // Table columns
  const columns: Column<AdminRestaurant>[] = [
    {
      header: "ID",
      render: (row) => row.restaurantId,
    },
    {
      header: "Restaurant",
      render: (row) => row.name,
    },
    {
      header: "Owner",
      render: (row) => row.ownerName,
    },
    {
      header: "City",
      render: (row) => row.city || "-",
    },
    {
      header: "Status",
      render: (row) => <StatusChip status={row.approvalStatus} />,
    },
    {
      header: "Open",
      render: (row) => (row.open ? "Yes" : "No"),
    },
    {
      header: "Created At",
      render: (row) => new Date(row.createdAt).toLocaleDateString("en-IN"),
    },
    {
      header: "Actions",
      render: (row) => (
        <Stack direction="row" spacing={1} alignItems="center">
          {row.approvalStatus === "PENDING" && (
            <>
              <Button
                size="small"
                variant="outlined"
                color="success"
                onClick={() => openAction(row, "approve")}
              >
                Approve
              </Button>

              <Button
                size="small"
                variant="outlined"
                color="error"
                onClick={() => openReject(row)}
              >
                Reject
              </Button>
            </>
          )}

          {row.approvalStatus === "APPROVED" && (
            <Button
              size="small"
              variant="outlined"
              color="error"
              onClick={() => openAction(row, "block")}
            >
              Block
            </Button>
          )}

          {row.approvalStatus === "BLOCKED" && (
            <Button
              size="small"
              variant="outlined"
              color="success"
              onClick={() => openAction(row, "unblock")}
            >
              Unblock
            </Button>
          )}

          {row.approvalStatus === "REJECTED" && (
            <Typography
              variant="body2"
              color="error"
              sx={{
                maxWidth: 220,
                overflowWrap: "anywhere",
              }}
            >
              {row.rejectionReason || "Rejected"}
            </Typography>
          )}
        </Stack>
      ),
    },
  ];

  const actionLabel =
    action === "approve" ? "Approve" : action === "block" ? "Block" : "Unblock";

  return (
    <Box>
      <Typography variant="h4" fontWeight={700} mb={3}>
        Restaurants
      </Typography>

      {/* Search and status filter */}
      <Stack direction={{ xs: "column", sm: "row" }} spacing={2} mb={3}>
        <TextField
          label="Search restaurants"
          size="small"
          value={search}
          onChange={(event) => {
            setSearch(event.target.value);
            setPage(0);
          }}
          sx={{
            backgroundColor: "white",
            minWidth: 250,
          }}
        />

        <TextField
          select
          label="Status"
          size="small"
          value={status}
          onChange={(event) => {
            setStatus(event.target.value as ApprovalStatus | "");
            setPage(0);
          }}
          sx={{
            minWidth: 180,
            backgroundColor: "white",
          }}
        >
          <MenuItem value="">All Statuses</MenuItem>
          <MenuItem value="PENDING">Pending</MenuItem>
          <MenuItem value="APPROVED">Approved</MenuItem>
          <MenuItem value="REJECTED">Rejected</MenuItem>
          <MenuItem value="BLOCKED">Blocked</MenuItem>
        </TextField>
      </Stack>

      {/* API error */}
      {error && (
        <Alert
          severity="error"
          sx={{ mb: 2 }}
          action={
            <Button
              color="inherit"
              onClick={() => setRefresh((previous) => previous + 1)}
            >
              Retry
            </Button>
          }
        >
          {error}
        </Alert>
      )}

      {/* Restaurant table */}
      {!error && (
        <DataTable<AdminRestaurant>
          columns={columns}
          rows={rows}
          getRowId={(row) => row.restaurantId}
          page={page}
          totalItems={totalItems}
          pageSize={pageSize}
          onPageChange={setPage}
          onPageSizeChange={(size) => {
            setPageSize(size);
            setPage(0);
          }}
          loading={loading}
        />
      )}

      {/* Approve / Block / Unblock dialog */}
      <ConfirmDialog
        open={action !== null}
        title={`${actionLabel} Restaurant?`}
        message={`Are you sure you want to ${
          action || ""
        } ${selected?.name || ""}?`}
        confirmText={actionLabel}
        confirmColor={action === "block" ? "error" : "success"}
        loading={actionLoading}
        onClose={closeAction}
        onConfirm={handleAction}
      />

      {/* Reject restaurant dialog */}
      <Dialog
        open={rejectOpen}
        onClose={actionLoading ? undefined : closeReject}
        disableEscapeKeyDown={actionLoading}
        fullWidth
        maxWidth="sm"
      >
        <DialogTitle>Reject {selected?.name}</DialogTitle>

        <DialogContent>
          <TextField
            label="Rejection Reason"
            value={reason}
            onChange={(event) => setReason(event.target.value)}
            disabled={actionLoading}
            fullWidth
            required
            multiline
            rows={4}
            margin="normal"
          />
        </DialogContent>

        <DialogActions>
          <Button onClick={closeReject} disabled={actionLoading}>
            Cancel
          </Button>

          <Button
            variant="contained"
            color="error"
            onClick={handleReject}
            disabled={!reason.trim() || actionLoading}
          >
            {actionLoading ? "Please wait..." : "Reject Restaurant"}
          </Button>
        </DialogActions>
      </Dialog>

      {/* Success and error notification */}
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
          variant="filled"
          onClose={() => setNotification(null)}
        >
          {notification?.message}
        </Alert>
      </Snackbar>
    </Box>
  );
}
