import asyncio
from copilot import CopilotClient,PermissionHandler
from pathlib import Path

async def find_bugs(project_path: str, target_package: str):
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
        Analyze all Java classes in `{project_path}/src/main/java/{target_package}` 
        (Services, Controllers, Entities and Utilities).
        For each class List out defects and suggeted code changes.  
        """

        print("Starting Spring Boot Defect Agent...\n")
        response = await session.send_and_wait(prompt, timeout=300.0)
        #print("\n--- Agent Summary ---")
        #print(response.data.content)
        output_path = Path("bug_agent_output.txt")
        output_path.parent.mkdir(parents=True, exist_ok=True)
        output_path.write_text(response.data.content, encoding="utf-8")
        print(f"Successfully created {output_path}")
    finally:
        await client.stop()

if __name__ == "__main__":
    # Point to your Spring Boot root folder and package path
    PROJECT_DIR = str(Path(__file__).resolve().parent.parent)
    PACKAGE_PATH = "com/mojentic/api"

    asyncio.run(find_bugs(PROJECT_DIR, PACKAGE_PATH ))
