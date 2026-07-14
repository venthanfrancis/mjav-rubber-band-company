interface ApiErrorBody {
  message?: string;
  errors?: Record<string, string>;
}

export function getApiErrorMessage(error: unknown, fallbackMessage: string): string {
  const apiError = getApiErrorBody(error);

  if (!apiError) {
    return fallbackMessage;
  }

  const validationMessages = Object.values(apiError.errors ?? {}).filter(Boolean);

  if (apiError.message === 'Validation failed' && validationMessages.length > 0) {
    return validationMessages.join(' ');
  }

  if (apiError.message?.trim()) {
    return apiError.message;
  }

  if (validationMessages.length > 0) {
    return validationMessages.join(' ');
  }

  return fallbackMessage;
}

function getApiErrorBody(error: unknown): ApiErrorBody | null {
  if (!error || typeof error !== 'object') {
    return null;
  }

  const response = (error as { error?: unknown }).error;

  if (!response) {
    return null;
  }

  if (typeof response === 'string') {
    return { message: response };
  }

  if (typeof response !== 'object') {
    return null;
  }

  return response as ApiErrorBody;
}
