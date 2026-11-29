# Heart Rate Telnet

**Languages:** [English](#english) | [简体中文](#简体中文) | [繁體中文](#繁體中文)

---

## English

A heart-rate sharing tool. It reads the watch's optical heart-rate sensor and runs a **TCP server on port 10000**, pushing the latest heart-rate value (plain-text number plus newline) to every connected client once per second. Phones, computers, Raspberry Pi and other devices can then consume the heart rate over the network without any official SDK.

**No root required.**

### Protocol

- Transport: TCP, port `10000`
- Encoding: UTF-8
- Payload: one integer per line (heart rate in BPM), terminated by `\n`
- Rate: about once per second

### Requirements

- Permissions: `BODY_SENSORS` (runtime consent on Android 10+), `INTERNET`, `WAKE_LOCK`.
- The watch and the client must be on the **same Wi-Fi**.
- Wear the watch and wait until the sensor shows a real reading before connecting.
- Multiple clients can connect simultaneously; the screen is kept on while the app is in the foreground.

### Connect a client

```bash
telnet 192.168.1.50 10000
# or
nc 192.168.1.50 10000
```

Each second a line such as `72` is received.

### Install

```bash
adb install bins/wearos-heartrate-telnet.apk
```

### Artifact

| File | Size | MD5 |
|---|---:|---|
| bins/wearos-heartrate-telnet.apk | 545,267 B | `27a032594ac3a345a2b24e8e2b60ec47` |

### Repository layout

```
bins/   Prebuilt APK
src/    Decompiled source (manifest, Java, resources)
```

### License and terms

Licensed under the MIT License — see [LICENSE](LICENSE). Terms: [DISCLAIMER.md](DISCLAIMER.md). For lawful use on your own device and testing only.

---

## 简体中文

一个心率数据共享工具。读取手表光学心率传感器，在手表上启动 **TCP 服务器（端口 10000）**，每秒把最新心率值（纯文本数字 + 换行）推送给所有已连接的客户端。手机、电脑、树莓派等设备即可通过网络获取心率，无需官方 SDK。

**不需要 root。**

### 协议

- 传输：TCP，端口 `10000`
- 编码：UTF-8
- 数据：每行一个整数（心率，单位 BPM），以 `\n` 结尾
- 频率：约每秒一次

### 要求

- 权限：`BODY_SENSORS`（Android 10+ 需手动同意）、`INTERNET`、`WAKE_LOCK`。
- 手表与客户端必须连接**同一个 Wi-Fi**。
- 先佩戴好手表，等传感器显示真实读数后再连接。
- 支持多客户端同时连接；App 在前台时屏幕常亮。

### 客户端连接

```bash
telnet 192.168.1.50 10000
# 或
nc 192.168.1.50 10000
```

每秒收到一行，例如 `72`。

### 安装

```bash
adb install bins/wearos-heartrate-telnet.apk
```

### 产物

| 文件 | 大小 | MD5 |
|---|---:|---|
| bins/wearos-heartrate-telnet.apk | 545,267 B | `27a032594ac3a345a2b24e8e2b60ec47` |

### 仓库结构

```
bins/   预编译 APK
src/    反编译源码（清单、Java、资源）
```

### 许可证与条款

采用 MIT 许可证，见 [LICENSE](LICENSE)；使用条款见 [DISCLAIMER.md](DISCLAIMER.md)。仅供在你自己的设备上合法使用及测试。

---

## 繁體中文

一個心率資料共享工具。讀取手錶光學心率感測器，在手錶上啟動 **TCP 伺服器（連接埠 10000）**，每秒把最新心率值（純文字數字 + 換行）推播給所有已連線的用戶端。手機、電腦、樹莓派等裝置即可透過網路取得心率，無需官方 SDK。

**不需要 root。**

### 協議

- 傳輸：TCP，連接埠 `10000`
- 編碼：UTF-8
- 資料：每一行一個整數（心率，單位 BPM），以 `\n` 結尾
- 頻率：約每秒一次

### 需求

- 權限：`BODY_SENSORS`（Android 10+ 需手動同意）、`INTERNET`、`WAKE_LOCK`。
- 手錶與用戶端必須連線**同一個 Wi-Fi**。
- 先佩戴好手錶，等感測器顯示真實讀數後再連線。
- 支援多用戶端同時連線；App 在前景時螢幕恆亮。

### 用戶端連線

```bash
telnet 192.168.1.50 10000
# 或
nc 192.168.1.50 10000
```

每秒收到一行，例如 `72`。

### 安裝

```bash
adb install bins/wearos-heartrate-telnet.apk
```

### 產物

| 檔案 | 大小 | MD5 |
|---|---:|---|
| bins/wearos-heartrate-telnet.apk | 545,267 B | `27a032594ac3a345a2b24e8e2b60ec47` |

### 倉庫結構

```
bins/   預編譯 APK
src/    反編譯原始碼（清單、Java、資源）
```

### 授權條款與條件

採用 MIT 授權條款，見 [LICENSE](LICENSE)；使用條款見 [DISCLAIMER.md](DISCLAIMER.md)。僅供在你自己的裝置上合法使用及測試。

---

## Donate

**English:** If you would like to donate to me:

**简体中文：** 如果你想捐赠支持我：

**繁體中文：** 如果你想捐贈支持我：

- USDT (BEP20): `0xf411865df639a6c39ba628856c4b193a3f7779a0`
- USDT (TRC20): `TCcHxQaE9As3a2nUBPYXXgue4HsPeHot8s`
- USDT (ERC20): `0xf411865df639a6c39ba628856c4b193a3f7779a0`
- HKD (FPS): Bank `930 EPAYLINKS TECHNOLOGY CO., LIMITED`; Account `ricklou2@outlook.com`
