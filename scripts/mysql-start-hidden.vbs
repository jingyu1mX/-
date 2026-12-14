' 隐藏启动露营地系统 MySQL 实例（用户数据目录），不弹控制台窗口
' 已在运行则跳过；否则以隐藏窗口启动并保持等待，使任务保持 Running
Set sh = CreateObject("WScript.Shell")
Set exec = sh.Exec("netstat -ano")
Do While Not exec.StdOut.AtEndOfStream
  line = exec.StdOut.ReadLine
  If InStr(line, ":3306") > 0 And InStr(line, "LISTENING") > 0 Then WScript.Quit
Loop
sh.Run """C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe"" --datadir=""C:\Users\86187\mysql80-data"" --port=3306 --bind-address=127.0.0.1", 0, True
