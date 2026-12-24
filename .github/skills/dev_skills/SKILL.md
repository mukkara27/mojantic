# API Error Handling Workflow

## Instructions
1. Inspect the controller or service layer for uncaught exceptions.
2. Wrap domain errors using our standard `ApiErrorResponse` DTO.
3. Map validation errors to HTTP `400` and missing resources to HTTP `404`.


## Rules
- Never expose raw stack traces in production responses.
