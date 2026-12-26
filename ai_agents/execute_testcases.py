import asyncio
import os
from copilot import CopilotClient,PermissionHandler
from pathlib import Path

async def execute_testcase(project_path: str):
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
        Execute all test cases and provide results.
        """    
     
        

        print("Starting Spring Boot Dev Agent...\n")
        response = await session.send_and_wait(prompt, timeout=400.0)
        #print("\n--- Dev Agent Summary ---")
        #print(response.data.content)

        output_path = Path("test_execution_results.txt")
        output_path.parent.mkdir(parents=True, exist_ok=True)
        output_path.write_text(response.data.content, encoding="utf-8")
        print(f"Successfully created {output_path}")
    

    finally:
        await client.stop()

if __name__ == "__main__":
    # Point to your Spring Boot root folder and package path
    PROJECT_DIR = str(Path(__file__).resolve().parent.parent)
    asyncio.run(execute_testcase(PROJECT_DIR))
