import asyncio
import os
from copilot import CopilotClient,PermissionHandler
from pathlib import Path

async def implement_new_feature(project_path: str, target_package: str, skill_path: str):
    # Initialize and start the Copilot agent runtime
    print(project_path)
    client = CopilotClient()
    await client.start()

    try:
        # Create an agent session configured with your custom Spring Boot skill
        session = await client.create_session(
            model="auto",
            skill_directories=[skill_path],
            working_directory=project_path,
            on_permission_request=PermissionHandler.approve_all,
            )

        with open("{project_path}/ai_agents/input_new_feature.txt", "r", encoding="utf-8") as file:
            content = file.read()
            print(content)
       

        print("Starting Spring Boot Dev Agent...\n")
        response = await session.send_and_wait(content, timeout=400.0)
        print("\n--- Dev Agent Summary ---")
        print(response.data.content)

    finally:
        await client.stop()

if __name__ == "__main__":
    # Point to your Spring Boot root folder and package path
    PROJECT_DIR = str(Path(__file__).resolve().parent.parent)
    print(PROJECT_DIR)
    SKILL_DIR = "{PROJECT_DIR}/ai_agents/dev_skill"
    PACKAGE_PATH = "com/mojentic/api"
    
    asyncio.run(implement_new_feature(PROJECT_DIR, PACKAGE_PATH, SKILL_DIR ))
