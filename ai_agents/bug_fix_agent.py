import asyncio
import os
from copilot import CopilotClient,PermissionHandler
from pathlib import Path

async def fix_bugs(project_path: str, target_package: str, skill_path: str):
    # Initialize and start the Copilot agent runtime
    client = CopilotClient()
    await client.start()

    try:
        # Create an agent session configured with your custom Spring Boot skill
        session = await client.create_session(
            model="auto",
            working_directory=project_path,
            on_permission_request=PermissionHandler.approve_all,
            )

        prompt = f"""
` Fix following defects and update code in UrlController class in `{project_path}/src/main/java/{target_package}`
- **Name typo:** `getShirtUrl` should be `createShortUrl` or `generateShortUrl`.
- **Wrong HTTP status:** POST creation should return `201 CREATED`, not `200 OK`.
- **Missing request validation:** Add `@Valid` and Bean Validation constraints on `Url`. The controller currently accepts empty/malformed entities.
- **Field injection:** Replace `@Autowired` field injection with constructor injection.
- **Missing `consumes`:** Declare `consumes = MediaType.APPLICATION_JSON_VALUE`.
- **Missing redirect endpoint:** A short URL service should expose a route that redirects to `originalUrl`; currently, only creation and lookup exist.
- **Overly generic method/response types:** Use `ResponseEntity<List<Url>>` or a DTO rather than exposing the JPA entity.
"""

        print("Starting Spring Boot Defect Fix Agent...\n")
        response = await session.send_and_wait(prompt, timeout=300.0)
        print("\n--- Agent Summary ---")
        print(response.data.content)

    finally:
        await client.stop()

if __name__ == "__main__":
    # Point to your Spring Boot root folder and package path
    PROJECT_DIR = "C:/Users/mukka/AI_WORKSPACE_BRANCH/mojantic"
    SKILL_DIR = "C:/Users/mukka/AI_WORKSPACE_BRANCH/mojantic/ai_agents"
    PACKAGE_PATH = "com/mojentic/api"

    asyncio.run(fix_bugs(PROJECT_DIR, PACKAGE_PATH, SKILL_DIR ))