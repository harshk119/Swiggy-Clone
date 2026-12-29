import { getOwners, blockOwner, unblockOwner } from "../../api/adminApi";

import type { AdminOwner } from "../../types/admin";

import type { Column } from "../../components/common/DataTable";

import AccountManagement from "../../components/admin/AccountManagement";
import StatusChip from "../../components/common/StatusChip";

export default function Owners() {
  const columns: Column<AdminOwner>[] = [
    {
      header: "ID",
      render: (row) => row.ownerId,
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
      header: "Restaurant",
      render: (row) => row.restaurantName || "Not Created",
    },
    {
      header: "Restaurant Status",
      render: (row) =>
        row.restaurantApprovalStatus ? (
          <StatusChip status={row.restaurantApprovalStatus} />
        ) : (
          "-"
        ),
    },
    {
      header: "Created At",
      render: (row) => new Date(row.createdAt).toLocaleDateString("en-IN"),
    },
  ];

  return (
    <AccountManagement<AdminOwner>
      title="Restaurant Owners"
      columns={columns}
      getRowId={(row) => row.ownerId}
      fetchAccounts={getOwners}
      blockAccount={blockOwner}
      unblockAccount={unblockOwner}
    />
  );
}
