package com.example

import android.os.Bundle
import android.view.HapticFeedbackConstants
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ConnectionProfile
import com.example.ui.ControllerMode
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.RemoteViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: RemoteViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme(darkTheme = true) {
        Scaffold(
          modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070913))
        ) { innerPadding ->
          GameRemoteDashboard(
            viewModel = viewModel,
            modifier = Modifier.padding(innerPadding)
          )
        }
      }
    }
  }
}

// Global cyber/neon color overrides
val CyberBlue = Color(0xFF00C3FF)
val CyberPurple = Color(0xFFCE00FF)
val CyberDark = Color(0xFF0B0E17)
val CyberCardBg = Color(0xFF131722)
val CyberGreen = Color(0xFF00FF7F)
val CyberRed = Color(0xFFFF3366)
val CyberYellow = Color(0xFFFFCC00)
val CyberOrange = Color(0xFFFF6C00)

@Composable
fun GameRemoteDashboard(
  viewModel: RemoteViewModel,
  modifier: Modifier = Modifier
) {
  val currentMode by viewModel.currentMode.collectAsStateWithLifecycle()
  val ipAddress by viewModel.ipAddress.collectAsStateWithLifecycle()
  val portValue by viewModel.portValue.collectAsStateWithLifecycle()
  val hapticEnabled by viewModel.hapticEnabled.collectAsStateWithLifecycle()
  val sensitivity by viewModel.sensitivity.collectAsStateWithLifecycle()
  val trafficLogs by viewModel.trafficLogs.collectAsStateWithLifecycle()
  val savedProfiles by viewModel.savedProfiles.collectAsStateWithLifecycle()

  var showSetupDialog by remember { mutableStateOf(false) }
  var showConnectionSheet by remember { mutableStateOf(false) }
  var showLogsConsole by remember { mutableStateOf(false) }

  val view = LocalView.current
  val triggerHaptic = {
    if (hapticEnabled) {
      view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF080911))
  ) {
    // 1. Sleek Cyber Header
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
        .border(1.dp, Brush.horizontalGradient(listOf(CyberBlue, CyberPurple)), RoundedCornerShape(16.dp)),
      colors = CardDefaults.cardColors(containerColor = CyberCardBg)
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column {
            Text(
              text = "APEX CONTROL",
              fontSize = 18.sp,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
              letterSpacing = 1.sp
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(top = 2.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(if (trafficLogs.isNotEmpty()) CyberGreen else CyberRed)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (ipAddress.isNotEmpty()) "$ipAddress:$portValue" else "Configure PC Target",
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.LightGray
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Setup Info Dialog Trigger
            IconButton(
              onClick = {
                triggerHaptic()
                showSetupDialog = true
              },
              colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.08f))
            ) {
              Icon(Icons.Default.Info, contentDescription = "Receiver Setup", tint = CyberBlue)
            }

            // Connection Settings Panel Trigger
            IconButton(
              onClick = {
                triggerHaptic()
                showConnectionSheet = true
              },
              colors = IconButtonDefaults.iconButtonColors(containerColor = CyberBlue.copy(alpha = 0.15f))
            ) {
              Icon(Icons.Default.Settings, contentDescription = "Manage connections", tint = CyberBlue)
            }
          }
        }

        // Mini Profile horizontal switcher
        if (savedProfiles.size > 1) {
          Spacer(modifier = Modifier.height(8.dp))
          Text(text = "Connect Station:", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
          LazyRow(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            items(savedProfiles) { profile ->
              val isSelected = profile.ipAddress == ipAddress && profile.port == portValue
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (isSelected) CyberBlue.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f))
                  .border(
                    width = 1.dp,
                    color = if (isSelected) CyberBlue else Color.Transparent,
                    shape = RoundedCornerShape(8.dp)
                  )
                  .clickable {
                    triggerHaptic()
                    viewModel.selectProfile(profile)
                  }
                  .padding(vertical = 4.dp, horizontal = 10.dp)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = profile.label,
                    fontSize = 11.sp,
                    color = if (isSelected) Color.White else Color.LightGray,
                    fontWeight = FontWeight.Bold
                  )
                  if (!isSelected) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                      imageVector = Icons.Default.Delete,
                      contentDescription = "Delete",
                      tint = Color.Gray,
                      modifier = Modifier
                        .size(12.dp)
                        .clickable { viewModel.deleteProfile(profile) }
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // 2. Settings slider & parameter row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.weight(1f)
      ) {
        Icon(Icons.Default.Refresh, contentDescription = "Sensitivity", tint = Color.Gray, modifier = Modifier.size(14.dp))
         Text(
           text = "Sensitivity: ${(sensitivity * 10).toInt() / 10f}x",
           fontSize = 11.sp,
           color = Color.LightGray
         )
         Slider(
           value = sensitivity,
           onValueChange = { viewModel.setSensitivity(it) },
           valueRange = 0.5f..4.5f,
           modifier = Modifier
             .height(24.dp)
             .weight(1f)
             .padding(horizontal = 4.dp),
           colors = SliderDefaults.colors(
             thumbColor = CyberBlue,
             activeTrackColor = CyberBlue.copy(alpha = 0.4f),
             inactiveTrackColor = Color.White.copy(alpha = 0.08f)
           )
         )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Haptic", fontSize = 11.sp, color = Color.LightGray)
        Spacer(modifier = Modifier.width(4.dp))
        Switch(
          checked = hapticEnabled,
          onCheckedChange = { viewModel.setHapticsEnabled(it) },
          colors = SwitchDefaults.colors(
            checkedThumbColor = CyberBlue,
            checkedTrackColor = CyberBlue.copy(alpha = 0.3f),
            uncheckedThumbColor = Color.Gray,
            uncheckedTrackColor = Color.White.copy(alpha = 0.05f)
          ),
          thumbContent = {}
        )
      }
    }

    // 3. Controller Mode Segmented Navigation
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(12.dp))
        .padding(4.dp),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      val modes = listOf(
        ControllerMode.GAMEPAD to "🎮 Pad",
        ControllerMode.TRACKPAD to "🖱️ Track",
        ControllerMode.WASD to "⌨️ WASD",
        ControllerMode.MEDIA to "🎵 Media"
      )

      modes.forEach { (mode, label) ->
        val isSelected = currentMode == mode
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .weight(1f)
            .height(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) CyberBlue.copy(alpha = 0.15f) else Color.Transparent)
            .border(
              width = 1.dp,
              color = if (isSelected) CyberBlue else Color.Transparent,
              shape = RoundedCornerShape(8.dp)
            )
            .clickable {
              triggerHaptic()
              viewModel.setMode(mode)
            }
        ) {
          Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isSelected) Color.White else Color.Gray
          )
        }
      }
    }

    // 4. Content Remote Panel
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 12.dp)
    ) {
      when (currentMode) {
        ControllerMode.GAMEPAD -> GamepadPane(viewModel, triggerHaptic)
        ControllerMode.TRACKPAD -> TrackpadPane(viewModel, sensitivity, triggerHaptic)
        ControllerMode.WASD -> WasdKeyboardPane(viewModel, triggerHaptic)
        ControllerMode.MEDIA -> MediaCenterPane(viewModel, triggerHaptic)
        ControllerMode.SETUP -> {} // Handled by dialog trigger instead
      }
    }

    // 5. Expandable Outgoing Live Log Console
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp)),
      colors = CardDefaults.cardColors(containerColor = CyberDark)
    ) {
      Column(modifier = Modifier.padding(8.dp)) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable {
              triggerHaptic()
              showLogsConsole = !showLogsConsole
            },
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Refresh, contentDescription = "Console", tint = CyberBlue, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("LIVE UDP TRAFFIC", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberBlue, letterSpacing = 1.sp)
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            if (showLogsConsole) {
              Text(
                "Clear",
                fontSize = 11.sp,
                color = Color.LightGray,
                modifier = Modifier
                  .clickable {
                    triggerHaptic()
                    viewModel.clearLogs()
                  }
                  .padding(end = 12.dp)
              )
            }
            Icon(
              imageVector = if (showLogsConsole) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
              contentDescription = "Toggle logs",
              tint = Color.Gray,
              modifier = Modifier.size(16.dp)
            )
          }
        }

        if (showLogsConsole) {
          Spacer(modifier = Modifier.height(6.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(110.dp)
              .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
              .padding(6.dp)
          ) {
            if (trafficLogs.isEmpty()) {
              Text(
                "Waiting for actions... Touch gamepad or trackpad above.",
                fontSize = 11.sp,
                color = Color.DarkGray,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.align(Alignment.Center)
              )
            } else {
              LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(trafficLogs) { log ->
                  Text(
                    text = log,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = if (log.contains("Error")) CyberRed else CyberGreen
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  // CONNECTION SHEET DIALOG
  if (showConnectionSheet) {
    AlertDialog(
      onDismissRequest = { showConnectionSheet = false },
      title = {
        Text("Connection Settings", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
      },
      text = {
        var ipInput by remember { mutableStateOf(ipAddress) }
        var portInput by remember { mutableStateOf(portValue.toString()) }

        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Text(
            text = "Enter the IP address of your gaming PC. Ensure both devices are connected to the same Wi-Fi router.",
            fontSize = 13.sp,
            color = Color.LightGray
          )

          OutlinedTextField(
            value = ipInput,
            onValueChange = { ipInput = it },
            label = { Text("PC IP Address", color = CyberBlue) },
            placeholder = { Text("e.g. 192.168.1.104") },
            textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = CyberBlue,
              unfocusedBorderColor = Color.Gray
            ),
            modifier = Modifier.fillMaxWidth()
          )

          OutlinedTextField(
            value = portInput,
            onValueChange = { portInput = it },
            label = { Text("Port", color = CyberBlue) },
            placeholder = { Text("5000") },
            textStyle = TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = CyberBlue,
              unfocusedBorderColor = Color.Gray
            ),
            modifier = Modifier.fillMaxWidth()
          )

          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Button(
              onClick = {
                triggerHaptic()
                viewModel.updateConnectionSettings(ipInput, portInput)
                showConnectionSheet = false
              },
              colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
              shape = RoundedCornerShape(8.dp)
            ) {
              Text("Save Settings", color = Color.Black, fontWeight = FontWeight.Bold)
            }
            TextButton(onClick = { showConnectionSheet = false }) {
              Text("Cancel", color = Color.LightGray)
            }
          }
        }
      },
      confirmButton = {},
      containerColor = CyberCardBg,
      shape = RoundedCornerShape(24.dp)
    )
  }

  // PYTHON SETUP GUIDE DIALOG
  if (showSetupDialog) {
    val pythonScript = """# ==========================================
# APEX PC REMOTE - RECEIVER SERVER
# Requirements: pip install pynput
# ==========================================
import socket
import sys

try:
    from pynput.keyboard import Controller as KController, Key
    from pynput.mouse import Controller as MController, Button
    keyboard = KController()
    mouse = MController()
except ImportError:
    print("Error: 'pynput' library is missing.")
    print("Please install via command: pip install pynput")
    sys.exit(1)

# Map definitions
KEY_MAP = {
    "A": 'a', "B": 'b', "X": 'x', "Y": 'y',
    "W": 'w', "S": 's', "D": 'd',
    "SPACE": Key.space, "SHIFT": Key.shift,
    "CTRL": Key.ctrl, "ALT": Key.alt,
    "ENTER": Key.enter, "ESC": Key.esc,
    "UP": Key.up, "DOWN": Key.down,
    "LEFT": Key.left, "RIGHT": Key.right,
}

GAMEPAD_MAP = {
    "DPAD_UP": "W", "DPAD_DOWN": "S",
    "DPAD_LEFT": "A", "DPAD_RIGHT": "D",
    "BTN_A": "SPACE", "BTN_B": "ESC",
    "BTN_X": "SHIFT", "BTN_Y": "CTRL",
    "BTN_L1": 'q', "BTN_R1": 'e',
    "BTN_L2": 'z', "BTN_R2": 'c',
    "BTN_SELECT": 'm', "BTN_START": Key.enter
}

def handle_media(action):
    try:
        from pynput.keyboard import KeyCode
        if action == "MEDIA_VOL_UP":
            keyboard.press(KeyCode.from_vk(24 if sys.platform == "darwin" else 175))
            keyboard.release(KeyCode.from_vk(24 if sys.platform == "darwin" else 175))
        elif action == "MEDIA_VOL_DOWN":
            keyboard.press(KeyCode.from_vk(25 if sys.platform == "darwin" else 174))
            keyboard.release(KeyCode.from_vk(25 if sys.platform == "darwin" else 174))
        elif action == "MEDIA_MUTE":
            keyboard.press(KeyCode.from_vk(173))
            keyboard.release(KeyCode.from_vk(173))
        elif action == "MEDIA_NEXT":
            keyboard.press(Key.page_down)
            keyboard.release(Key.page_down)
        elif action == "MEDIA_PREV":
            keyboard.press(Key.page_up)
            keyboard.release(Key.page_up)
    except Exception as e:
        print(f"Media simulation error: {e}")

UDP_IP = "0.0.0.0"
UDP_PORT = 5000

# Try to look up local IP
try:
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    s.connect(("8.8.8.8", 80))
    local_ip = s.getsockname()[0]
    s.close()
except Exception:
    local_ip = "127.0.0.1"

sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
try:
    sock.bind((UDP_IP, UDP_PORT))
except Exception as e:
    print(f"Binding failed: {e}")
    sys.exit(1)

print("="*60)
print("              APEX PC REMOTE - RECEIVER SERVER          ")
print("="*60)
print(f" PC Connection IP: [ {local_ip} ]")
print(f" Port Number:      [ {UDP_PORT} ]")
print("-"*60)
print(" Enter the Connection IP in the Android app settings.")
print(" Waiting for game remote inputs...")
print("="*60)

held_keys = set()

while True:
    data, addr = sock.recvfrom(1024)
    command = data.decode('utf-8').strip()
    
    if command.startswith("MOUSE_MOVE,"):
        try:
            parts = command.split(",")
            dx = int(parts[1])
            dy = int(parts[2])
            mouse.move(dx, dy)
        except Exception:
            pass
            
    elif command.startswith("MOUSE_SCROLL,"):
        try:
            parts = command.split(",")
            dy = int(parts[1])
            mouse.scroll(0, dy)
        except Exception:
            pass
            
    elif command == "MOUSE_CLICK_LEFT":
        mouse.click(Button.left, 1)
    elif command == "MOUSE_CLICK_RIGHT":
        mouse.click(Button.right, 1)
        
    elif command.endswith("_DOWN") or command.endswith("_UP"):
        is_down = command.endswith("_DOWN")
        action_name = command.rsplit("_", 1)[0]
        
        target_key_repr = None
        if action_name.startswith("KEY_"):
            target_key_repr = action_name.split("_", 1)[1]
        elif action_name in GAMEPAD_MAP:
            target_key_repr = GAMEPAD_MAP[action_name]
            
        if target_key_repr:
            pynput_key = KEY_MAP.get(target_key_repr, target_key_repr)
            try:
                if is_down:
                    if pynput_key not in held_keys:
                        keyboard.press(pynput_key)
                        held_keys.add(pynput_key)
                        print(f"Pressed: {action_name} ➜ {target_key_repr}")
                else:
                    if pynput_key in held_keys:
                        keyboard.release(pynput_key)
                        held_keys.remove(pynput_key)
                        print(f"Released: {action_name} ➜ {target_key_repr}")
            except Exception as ex:
                pass
                
    elif command.startswith("MEDIA_"):
        handle_media(command)
"""

    val clipboardManager = LocalClipboardManager.current
    var copiedText by remember { mutableStateOf(false) }

    AlertDialog(
      onDismissRequest = { showSetupDialog = false },
      title = {
        Text("Direct PC Receiver Setup", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text(
            text = "Follow these simple steps to command your PC:",
            fontWeight = FontWeight.Bold,
            color = CyberBlue,
            fontSize = 14.sp
          )

          Text(
            text = "1. Ensure Python is installed on your PC.\n" +
                   "2. Open a terminal or powershell and install pynput:\n" +
                   "   pip install pynput\n" +
                   "3. Copy the Python script below and run it:\n" +
                   "   python pc_server.py\n" +
                   "4. Input the IP shown by the script into the app connection window.",
            color = Color.LightGray,
            fontSize = 12.sp,
            lineHeight = 18.sp
          )

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
              .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
              .padding(8.dp)
          ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text("pc_server.py", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.Gray)
                Button(
                  onClick = {
                    triggerHaptic()
                    clipboardManager.setText(AnnotatedString(pythonScript))
                    copiedText = true
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                  shape = RoundedCornerShape(4.dp),
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                  modifier = Modifier.height(24.dp)
                ) {
                  Text(
                    text = if (copiedText) "Copied!" else "Copy Script",
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = pythonScript.take(240) + "\n... [Rest of the script code is copyable] ...",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.LightGray,
                lineHeight = 14.sp
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            triggerHaptic()
            showSetupDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = CyberBlue)
        ) {
          Text("Got It", color = Color.Black, fontWeight = FontWeight.Bold)
        }
      },
      containerColor = CyberCardBg,
      shape = RoundedCornerShape(24.dp)
    )
  }
}

// -------------------------------------------------------------
// REMOTE MODES PANES
// -------------------------------------------------------------

@Composable
fun GamepadPane(
  viewModel: RemoteViewModel,
  triggerHaptic: () -> Unit
) {
  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.SpaceEvenly
  ) {
    // Top Row: Shoulder Triggers & Bumpers
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        GamepadBumper(label = "L2 Trigger", actionId = "BTN_L2", viewModel, triggerHaptic)
        GamepadBumper(label = "L1 Bumper", actionId = "BTN_L1", viewModel, triggerHaptic)
      }
      Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        GamepadBumper(label = "R2 Trigger", actionId = "BTN_R2", viewModel, triggerHaptic)
        GamepadBumper(label = "R1 Bumper", actionId = "BTN_R1", viewModel, triggerHaptic)
      }
    }

    // Mid Section: D-Pad (Left), Start/Select (Center), ABXY Cluster (Right)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // LEFT SIDE: Cross D-Pad
      Box(
        modifier = Modifier
          .size(150.dp)
          .padding(8.dp),
        contentAlignment = Alignment.Center
      ) {
        // Dpad background cross drawing
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          val thickness = w / 3f
          
          // Vert path
          drawRect(
            color = Color.White.copy(alpha = 0.05f),
            topLeft = Offset((w - thickness) / 2f, 0f),
            size = androidx.compose.ui.geometry.Size(thickness, h)
          )
          // Horiz path
          drawRect(
            color = Color.White.copy(alpha = 0.05f),
            topLeft = Offset(0f, (h - thickness) / 2f),
            size = androidx.compose.ui.geometry.Size(w, thickness)
          )
        }

        // direction layout buttons
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          GamepadDPadButton(Icons.Default.KeyboardArrowUp, "DPAD_UP", viewModel, triggerHaptic)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            GamepadDPadButton(Icons.Default.KeyboardArrowLeft, "DPAD_LEFT", viewModel, triggerHaptic)
            // Center Core block
            Box(
              modifier = Modifier
                .size(34.dp)
                .background(Color.Transparent, CircleShape)
            )
            GamepadDPadButton(Icons.Default.KeyboardArrowRight, "DPAD_RIGHT", viewModel, triggerHaptic)
          }
          GamepadDPadButton(Icons.Default.KeyboardArrowDown, "DPAD_DOWN", viewModel, triggerHaptic)
        }
      }

      // CENTER SIDE: Select / Start pill keys
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.width(60.dp)
      ) {
        GamepadSystemKey("SELECT", "BTN_SELECT", viewModel, triggerHaptic)
        GamepadSystemKey("START", "BTN_START", viewModel, triggerHaptic)
      }

      // RIGHT SIDE: Diamond Face Buttons ABXY
      Box(
        modifier = Modifier
          .size(150.dp)
          .padding(8.dp),
        contentAlignment = Alignment.Center
      ) {
         // Button diamond points
         Column(
           modifier = Modifier.fillMaxSize(),
           verticalArrangement = Arrangement.SpaceBetween,
           horizontalAlignment = Alignment.CenterHorizontally
         ) {
           GamepadFaceButton("Y", "BTN_Y", CyberYellow, viewModel, triggerHaptic)
           Row(
             modifier = Modifier.fillMaxWidth(),
             horizontalArrangement = Arrangement.SpaceBetween,
             verticalAlignment = Alignment.CenterVertically
           ) {
             GamepadFaceButton("X", "BTN_X", CyberBlue, viewModel, triggerHaptic)
             GamepadFaceButton("B", "BTN_B", CyberRed, viewModel, triggerHaptic)
           }
           GamepadFaceButton("A", "BTN_A", CyberGreen, viewModel, triggerHaptic)
         }
      }
    }
  }
}

@Composable
fun GamepadBumper(
  label: String,
  actionId: String,
  viewModel: RemoteViewModel,
  triggerHaptic: () -> Unit
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .width(100.dp)
      .height(40.dp)
      .clip(RoundedCornerShape(8.dp))
      .background(Color.White.copy(alpha = 0.08f))
      .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
      .pointerInput(actionId) {
        detectTapGestures(
          onPress = {
            triggerHaptic()
            viewModel.triggerAction("${actionId}_DOWN")
            tryAwaitRelease()
            viewModel.triggerAction("${actionId}_UP")
          }
        )
      }
  ) {
    Text(text = label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
  }
}

@Composable
fun GamepadDPadButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  actionId: String,
  viewModel: RemoteViewModel,
  triggerHaptic: () -> Unit
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .size(38.dp)
      .clip(RoundedCornerShape(6.dp))
      .background(Color.White.copy(alpha = 0.12f))
      .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
      .pointerInput(actionId) {
        detectTapGestures(
          onPress = {
            triggerHaptic()
            viewModel.triggerAction("${actionId}_DOWN")
            tryAwaitRelease()
            viewModel.triggerAction("${actionId}_UP")
          }
        )
      }
  ) {
    Icon(icon, contentDescription = actionId, tint = Color.White, modifier = Modifier.size(24.dp))
  }
}

@Composable
fun GamepadFaceButton(
  label: String,
  actionId: String,
  color: Color,
  viewModel: RemoteViewModel,
  triggerHaptic: () -> Unit
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .size(42.dp)
      .clip(CircleShape)
      .background(color.copy(alpha = 0.15f))
      .border(2.dp, color, CircleShape)
      .pointerInput(actionId) {
        detectTapGestures(
          onPress = {
            triggerHaptic()
            viewModel.triggerAction("${actionId}_DOWN")
            tryAwaitRelease()
            viewModel.triggerAction("${actionId}_UP")
          }
        )
      }
  ) {
    Text(text = label, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
  }
}

@Composable
fun GamepadSystemKey(
  label: String,
  actionId: String,
  viewModel: RemoteViewModel,
  triggerHaptic: () -> Unit
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .width(55.dp)
      .height(28.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(Color.White.copy(alpha = 0.08f))
      .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
      .pointerInput(actionId) {
        detectTapGestures(
          onPress = {
            triggerHaptic()
            viewModel.triggerAction(actionId)
          }
        )
      }
  ) {
    Text(text = label, color = Color.LightGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
  }
}

// -------------------------------------------------------------
// TRACKPAD MOUSE PANE
// -------------------------------------------------------------

@Composable
fun TrackpadPane(
  viewModel: RemoteViewModel,
  sens: Float,
  triggerHaptic: () -> Unit
) {
  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // Big Trackpad Window
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(Color.Black.copy(alpha = 0.35f))
        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
        .pointerInput(Unit) {
          detectDragGestures(
            onDrag = { change, dragAmount ->
              change.consume()
              val dx = (dragAmount.x * sens).toInt()
              val dy = (dragAmount.y * sens).toInt()
              viewModel.triggerAction("MOUSE_MOVE,$dx,$dy")
            }
          )
        },
      contentAlignment = Alignment.Center
    ) {
      // Draw grid matrix dots or crosshair lines behind trackpad for premium hardware feel
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        
        // Draw centered scope lines
        drawLine(
          color = Color.White.copy(alpha = 0.03f),
          start = Offset(0f, h / 2f),
          end = Offset(w, h / 2f),
          pathEffect = null,
          strokeWidth = 2f
        )
        drawLine(
          color = Color.White.copy(alpha = 0.03f),
          start = Offset(w / 2f, 0f),
          end = Offset(w / 2f, h),
          pathEffect = null,
          strokeWidth = 2f
        )
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
          Icons.Default.Refresh,
          contentDescription = "Trackpad",
          tint = Color.Gray.copy(alpha = 0.5f),
          modifier = Modifier.size(36.dp)
        )
        Text(
          text = "PRECISION TRACKPAD",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = Color.Gray,
          letterSpacing = 1.sp
        )
        Text(
          text = "Drag to slide PC cursor. Double tap pad to Left Click.",
          fontSize = 10.sp,
          color = Color.DarkGray
        )
      }

      // TAPPING layer
      Box(
        modifier = Modifier
          .fillMaxSize()
          .pointerInput(Unit) {
            detectTapGestures(
              onDoubleTap = {
                triggerHaptic()
                viewModel.triggerAction("MOUSE_CLICK_LEFT")
              },
              onTap = {
                triggerHaptic()
                viewModel.triggerAction("MOUSE_CLICK_LEFT")
              }
            )
          }
      )
    }

    // Scroll drag bar + Left/Right tactile buttons below
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(65.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Tactile Left Click Key
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .clip(RoundedCornerShape(12.dp))
          .background(Color.White.copy(alpha = 0.06f))
          .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
          .clickable {
            triggerHaptic()
            viewModel.triggerAction("MOUSE_CLICK_LEFT")
          }
      ) {
        Text("LEFT CLICK", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }

      // Vertical Scroll Strip
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .width(55.dp)
          .fillMaxHeight()
          .clip(RoundedCornerShape(12.dp))
          .background(CyberBlue.copy(alpha = 0.08f))
          .border(1.dp, CyberBlue.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
          .pointerInput(Unit) {
            detectDragGestures(
              onDrag = { change, dragAmount ->
                change.consume()
                // Scrolling delta
                val scrollVal = if (dragAmount.y > 0) -1 else 1
                viewModel.triggerAction("MOUSE_SCROLL,$scrollVal")
              }
            )
          }
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
          Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Scroll", tint = CyberBlue, modifier = Modifier.size(16.dp))
          Text("SCROLL", fontSize = 8.sp, color = CyberBlue, fontWeight = FontWeight.Black)
          Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Scroll", tint = CyberBlue, modifier = Modifier.size(16.dp))
        }
      }

      // Tactile Right Click Key
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .clip(RoundedCornerShape(12.dp))
          .background(Color.White.copy(alpha = 0.06f))
          .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
          .clickable {
            triggerHaptic()
            viewModel.triggerAction("MOUSE_CLICK_RIGHT")
          }
      ) {
        Text("RIGHT CLICK", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }
  }
}

// -------------------------------------------------------------
// WASD KEYBOARD PANE
// -------------------------------------------------------------

@Composable
fun WasdKeyboardPane(
  viewModel: RemoteViewModel,
  triggerHaptic: () -> Unit
) {
  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.SpaceEvenly
  ) {
    // Row 1: Escape (left) + W (centered keycaps style)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically
    ) {
      WasdKeycap("ESC", "KEY_ESC", widthDp = 65, color = CyberRed, viewModel, triggerHaptic)
      WasdKeycap("W", "KEY_W", widthDp = 50, color = CyberBlue, viewModel, triggerHaptic)
      WasdKeycap("ENTER", "KEY_ENTER", widthDp = 65, color = CyberGreen, viewModel, triggerHaptic)
    }

    // Row 2: A, S, D
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
    ) {
      WasdKeycap("A", "KEY_A", widthDp = 50, color = CyberBlue, viewModel, triggerHaptic)
      Spacer(modifier = Modifier.width(14.dp))
      WasdKeycap("S", "KEY_S", widthDp = 50, color = CyberBlue, viewModel, triggerHaptic)
      Spacer(modifier = Modifier.width(14.dp))
      WasdKeycap("D", "KEY_D", widthDp = 50, color = CyberBlue, viewModel, triggerHaptic)
    }

    // Row 3: Shift / Space / Ctrl
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      WasdKeycap("SHIFT", "KEY_SHIFT", widthDp = 80, color = CyberPurple, viewModel, triggerHaptic)
      WasdKeycap("SPACEBAR", "KEY_SPACE", widthDp = 130, color = Color.White, viewModel, triggerHaptic)
      WasdKeycap("CTRL", "KEY_CTRL", widthDp = 80, color = CyberPurple, viewModel, triggerHaptic)
    }
  }
}

@Composable
fun WasdKeycap(
  label: String,
  actionId: String,
  widthDp: Int,
  color: Color,
  viewModel: RemoteViewModel,
  triggerHaptic: () -> Unit
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .width(widthDp.dp)
      .height(52.dp)
      .clip(RoundedCornerShape(8.dp))
      .background(Color.White.copy(alpha = 0.05f))
      .border(2.dp, color.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
      .pointerInput(actionId) {
        detectTapGestures(
          onPress = {
            triggerHaptic()
            viewModel.triggerAction("${actionId}_DOWN")
            tryAwaitRelease()
            viewModel.triggerAction("${actionId}_UP")
          }
        )
      }
  ) {
    Text(
      text = label,
      color = Color.White,
      fontSize = 13.sp,
      fontWeight = FontWeight.Bold,
      textAlign = TextAlign.Center
    )
  }
}

// -------------------------------------------------------------
// MEDIA CENTER PANE
// -------------------------------------------------------------

@Composable
fun MediaCenterPane(
  viewModel: RemoteViewModel,
  triggerHaptic: () -> Unit
) {
  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // Presentation / Slide deck slide loop box
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(6.dp)
        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
      colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.02f))
    ) {
      Column(
        modifier = Modifier.padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text("PRESENTATION SLIDE MODE", fontSize = 11.sp, color = CyberOrange, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly
        ) {
          Button(
            onClick = {
              triggerHaptic()
              viewModel.triggerAction("MEDIA_PREV") // PageUp
            },
            colors = ButtonDefaults.buttonColors(containerColor = CyberOrange.copy(alpha = 0.2f)),
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
            shape = RoundedCornerShape(8.dp)
          ) {
            Text("◀ Pre Slide", color = Color.White, fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = {
              triggerHaptic()
              viewModel.triggerAction("MEDIA_NEXT") // PageDown
            },
            colors = ButtonDefaults.buttonColors(containerColor = CyberOrange.copy(alpha = 0.2f)),
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
            shape = RoundedCornerShape(8.dp)
          ) {
            Text("Next Slide ▶", color = Color.White, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Radial Media playback dial layout
    Text("PC SYSTEM VOLUME & PLAYBACK", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Volume Down dial
      IconButton(
        onClick = {
          triggerHaptic()
          viewModel.triggerAction("MEDIA_VOL_DOWN")
        },
        modifier = Modifier
          .size(56.dp)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.05f))
          .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
      ) {
        Text("VOL -", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }

      // Play / Pause core toggle
      IconButton(
        onClick = {
          triggerHaptic()
          viewModel.triggerAction("MEDIA_PLAY_PAUSE")
        },
        modifier = Modifier
          .size(76.dp)
          .clip(CircleShape)
          .background(CyberBlue.copy(alpha = 0.2f))
          .border(2.dp, CyberBlue, CircleShape)
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = "Play/Pause", tint = CyberBlue, modifier = Modifier.size(36.dp))
      }

      // Volume Up dial
      IconButton(
        onClick = {
          triggerHaptic()
          viewModel.triggerAction("MEDIA_VOL_UP")
        },
        modifier = Modifier
          .size(56.dp)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.05f))
          .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
      ) {
        Text("VOL +", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // System Mute button
    Button(
      onClick = {
        triggerHaptic()
        viewModel.triggerAction("MEDIA_MUTE")
      },
      colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
      shape = RoundedCornerShape(8.dp),
      modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
    ) {
      Text("MUTE", color = CyberRed, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
      Spacer(modifier = Modifier.width(6.dp))
      Text("Toggle Mute", color = Color.White)
    }
  }
}
