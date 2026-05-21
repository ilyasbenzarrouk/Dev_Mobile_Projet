Set shell = CreateObject("WScript.Shell")
Set fso = CreateObject("Scripting.FileSystemObject")
base = fso.GetParentFolderName(WScript.ScriptFullName)
cmd = "cmd /c cd /d """ & base & """ && python -m uvicorn main:app --host 127.0.0.1 --port 8000"
shell.Run cmd, 0, False
