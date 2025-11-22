# How to Access SOHB Digital Assistant Chat UI

## Quick Start

### Building and Running the App

```bash
# Navigate to project directory
cd "/run/media/vortex/CSE/CSE 327 NBM/Demo2/myapp"

# Clean and build
./gradlew clean build

# Install on device/emulator
./gradlew installDebug
```

### Launching SOHB Digital Assistant

1. **Open the App**
   - Look for your app in the launcher/home screen
   - Tap to open (shows the main menu with several buttons)

2. **Find the SOHB Button**
   - You'll see a main menu with options:
     - 🤖 Local LLM Chat
     - 🎨 AI Gallery (Full Features)
     - 👤 Contacts
     - 📖 **SOHB Digital Assistant** ← Click this one!

3. **Tap "📖 SOHB Digital Assistant"**
   - The chat interface will open
   - You should see:
     - Header: "SOHB Digital Assistant"
     - Subtitle: "Ask questions about the Standard Operating Handbook"
     - Empty chat area with welcome message
     - Text input field at the bottom with Send button

## Chat Interface Components

### Top Section (Header)
```
┌─────────────────────────────────┐
│ SOHB Digital Assistant          │
│ Ask questions about the         │
│ Standard Operating Handbook     │
└─────────────────────────────────┘
```

### Middle Section (Messages)
- Empty initially with "Welcome to SOHB Digital Assistant" message
- Messages appear as you chat
- User messages: right-aligned, blue background
- Assistant messages: left-aligned, gray background
- Each message shows a timestamp

### Bottom Section (Input)
```
┌─────────────────────────────────┐
│ [Text input field] │ [Send] │
│ "Ask about SOHB..."             │
└─────────────────────────────────┘
```

## Using the Chat

### Type Your First Message

1. **Click in the text field** at the bottom
2. **Type your question**, for example:
   - "What is SOHB?"
   - "How do I follow procedures?"
   - "Tell me about quality standards"

3. **Send the message** by:
   - Pressing the Send button, OR
   - Pressing the keyboard Send key

### Expected Response

**With Empty Database (Currently):**
- Bot response appears: "I couldn't find specific information..."
- Badge shows: ⚠ External Source (orange)
- Confidence: ~50%

**With Sample Data (After Setup):**
- Bot response: Relevant SOHB content
- Badge shows: ✓ From SOHB (green)
- Includes: Chapter and page reference
- Confidence: ~85-95%

## Chat Features

### Message Display
- ✓ Messages appear immediately
- ✓ Auto-scrolls to latest message
- ✓ Shows sender (user vs assistant)
- ✓ Displays timestamp

### Source Attribution
- **Green Badge (✓ From SOHB)**: Official handbook content
- **Orange Badge (⚠ External Source)**: Fallback answer when SOHB has no match
- **Confidence Score**: Shows how confident the answer is (0-100%)
- **Chapter & Page**: Shows where SOHB content came from

### Loading Indicator
- Thin progress bar appears during query processing
- Automatically disappears when response arrives
- Input disabled during loading

### Multi-line Input
- Text field automatically expands for longer messages
- Supports up to 120dp height
- Wraps text appropriately

## Common Issues & Solutions

### "Chat UI doesn't appear"
1. Check that you tapped the correct button (📖 SOHB Digital Assistant)
2. Look for the header "SOHB Digital Assistant" to confirm you're in the right screen
3. Try rotating device to refresh view
4. Restart the app if needed

### "Empty database" responses
- This is expected initially
- Follow SOHB_DATABASE_SETUP.md to add sample SOHB content
- After adding data, queries will return SOHB content with green badge

### "No Send button"
- The Send button appears on the right side of the input field
- It's enabled (white) when text is entered
- It's disabled (gray) when field is empty
- Try tapping the keyboard Send key instead

### "Text field not working"
- Try tapping directly in the input area
- Check that you're not using system input method restrictions
- Try clearing focus and tapping again

## Navigation

### Going Back
- Use Android back button to return to main menu
- From main menu, you can access other features or return to home

### Accessing Other Features
From main menu, you can also use:
- 🤖 Local LLM Chat - Talk to local language models
- 🎨 AI Gallery - Generate images with AI
- 👤 Contacts - Manage contacts

## Testing the Chat

### Test Case 1: Basic Message
```
Send: "Hello"
Expected: Bot responds with "Could not find..." message
```

### Test Case 2: Long Message
```
Send: "What is the standard procedure for quality assurance in the handbook?"
Expected: Message wraps and displays correctly
```

### Test Case 3: Multiple Messages
```
Send: "What is SOHB?"
Send: "Tell me about procedures"
Send: "Quality standards?"
Expected: All messages appear in order with correct alignment
```

### Test Case 4: Empty Query
```
Send: (Empty text field)
Expected: Send button is disabled, no action
```

## After Setting Up Database

Once you've populated the database with sample SOHB content:

### Test Query 1: "SOHB"
Expected response from Chapter 1, with ✓ From SOHB badge

### Test Query 2: "procedure"
Expected response from Chapter 2, with ✓ From SOHB badge

### Test Query 3: "quality"
Expected response from Chapter 3, with ✓ From SOHB badge

### Test Query 4: "unknown topic xyz"
Expected fallback response with ⚠ External Source badge

## Screenshot Locations

After running the app, screenshots will appear in:
- `/storage/emulated/0/Pictures/` (most emulators)
- Or use Android Studio's screenshot tool: Tools → Screenshots

## Performance

The chat should be:
- ✓ Responsive to input
- ✓ Fast message display
- ✓ Smooth scrolling
- ✓ Proper text wrapping
- ✓ Non-blocking UI during queries

## Next Steps

1. **Test the Chat UI** following the test cases above
2. **Populate Database** using SOHB_DATABASE_SETUP.md
3. **Try Real Queries** with actual SOHB content
4. **Check Source Attribution** works correctly with badges and references

## Support

If you still can't see the chat UI:
1. Check RUN_SOHB_ASSISTANT.md for build/run instructions
2. Verify APK installed correctly: `adb shell pm list packages | grep localllm`
3. Check logcat: `adb logcat | grep SOHBAssistant`
4. Ensure Android SDK is up to date

---

**You should now see the SOHB Digital Assistant chat interface!**

Try sending your first query to test it out. 🚀
