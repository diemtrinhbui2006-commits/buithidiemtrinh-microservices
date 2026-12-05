export function formatApiError(err, fallbackMessage = "Đã xảy ra lỗi!") {
  const data = err?.response?.data;
  if (!data) {
    return err?.message || fallbackMessage;
  }

  const baseMessage = data.message || data.error || fallbackMessage;
  const fieldErrors = data.errors || data.details;

  if (fieldErrors && typeof fieldErrors === "object") {
    const detailsList = Object.entries(fieldErrors)
      .map(([field, msg]) => `${field}: ${msg}`)
      .join(" | ");
    if (detailsList) {
      return `${baseMessage} (${detailsList})`;
    }
  }

  return baseMessage;
}
