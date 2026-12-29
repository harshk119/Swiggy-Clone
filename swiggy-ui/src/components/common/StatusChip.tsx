import { Chip } from "@mui/material";

import type { ApprovalStatus, AccountStatus } from "../../types/admin";

type Status = ApprovalStatus | AccountStatus;

interface StatusChipProps {
  status: Status;
}

export default function StatusChip({ status }: StatusChipProps) {
  const colors = {
    APPROVED: "success",
    ACTIVE: "success",
    PENDING: "warning",
    REJECTED: "error",
    BLOCKED: "error",
  } as const;

  return (
    <Chip
      label={status}
      color={colors[status]}
      size="small"
      variant="outlined"
    />
  );
}
