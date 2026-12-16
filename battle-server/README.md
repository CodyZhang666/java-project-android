# 联机对战服务端

在项目根目录运行：

```powershell
.\gradlew.bat :battle-server:run
```

服务端监听 TCP `8888` 端口。两台 Android 模拟器均填写 `10.0.2.2`；真机联调时填写运行服务端电脑的局域网 IP，并在防火墙中放行 TCP 8888。

协议使用一行一个 JSON：客户端发送 `SCORE`、`DEAD`；服务端发送 `WAITING`、`START`、`RIVAL_SCORE`、`RIVAL_DEAD`、`RESULT`、`ERROR`。
