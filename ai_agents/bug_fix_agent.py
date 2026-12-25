import asyncio
import os
from copilot import CopilotClient,PermissionHandler
from pathlib import Path

async def fix_bugs(project_path: str, target_package: str):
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
        with open("ai_agents/input_defects.txt", "r", encoding="utf-8") as file:
            content = file.read()
            print(content)

        print("Starting Spring Boot Defect Fix Agent...\n")
        response = await session.send_and_wait(content, timeout=300.0)
        print("\n--- Agent Summary ---")
        print(response.data.content)

    finally:
        await client.stop()

if __name__ == "__main__":
    # Point to your Spring Boot root folder and package path
    PROJECT_DIR = str(Path(__file__).resolve().parent.parent)
    PACKAGE_PATH = "com/mojentic/api"

    asyncio.run(fix_bugs(PROJECT_DIR, PACKAGE_PATH ))
