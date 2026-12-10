#!/usr/bin/env python3
"""
Asset generation script for Hero Adventure
Generates simple procedural graphics and audio placeholders
"""
import os
import struct
import math
import wave
import array

ASSETS_DIR = "/tmp/hero-adventure/core/src/main/assets"
IMAGES_DIR = os.path.join(ASSETS_DIR, "images")
SOUNDS_DIR = os.path.join(ASSETS_DIR, "sounds")
MUSIC_DIR = os.path.join(ASSETS_DIR, "music")
FONTS_DIR = os.path.join(ASSETS_DIR, "fonts")

for d in [IMAGES_DIR, SOUNDS_DIR, MUSIC_DIR, FONTS_DIR]:
    os.makedirs(d, exist_ok=True)

def generate_simple_png(filename, width, height, draw_func):
    """Generate a simple PNG file"""
    try:
        import zlib
        
        def write_png(f, width, height, pixels):
            # PNG header
            f.write(b'\x89PNG\r\n\x1a\n')
            
            # IHDR chunk
            ihdr = struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0)
            f.write(struct.pack('>I', len(ihdr)))
            f.write(b'IHDR')
            f.write(ihdr)
            f.write(struct.pack('>I', zlib.crc32(b'IHDR' + ihdr)))
            
            # IDAT chunk
            raw_data = bytearray()
            for y in range(height):
                raw_data.append(0)  # filter type
                for x in range(width):
                    idx = (y * width + x) * 4
                    raw_data.extend(pixels[idx:idx+4])
            
            compressed = zlib.compress(raw_data, 9)
            f.write(struct.pack('>I', len(compressed)))
            f.write(b'IDAT')
            f.write(compressed)
            f.write(struct.pack('>I', zlib.crc32(b'IDAT' + compressed)))
            
            # IEND chunk
            f.write(struct.pack('>I', 0))
            f.write(b'IEND')
            f.write(struct.pack('>I', zlib.crc32(b'IEND')))
        
        pixels = bytearray(width * height * 4)
        draw_func(pixels, width, height)
        
        with open(filename, 'wb') as f:
            write_png(f, width, height, pixels)
        print(f"Generated: {filename}")
    except Exception as e:
        print(f"Failed to generate {filename}: {e}")

# Generate simple UI elements
def draw_button(pixels, w, h):
    for y in range(h):
        for x in range(w):
            idx = (y * w + x) * 4
            # Rounded rect
            dx = min(x, w - 1 - x)
            dy = min(y, h - 1 - y)
            dist = min(dx, dy)
            if dist < 10:
                alpha = int(255 * dist / 10)
            else:
                alpha = 255
            pixels[idx] = 50    # R
            pixels[idx+1] = 130 # G
            pixels[idx+2] = 200 # B
            pixels[idx+3] = alpha

def draw_coin(pixels, w, h):
    cx, cy = w // 2, h // 2
    r = min(w, h) // 2 - 2
    for y in range(h):
        for x in range(w):
            idx = (y * w + x) * 4
            dx, dy = x - cx, y - cy
            if dx*dx + dy*dy <= r*r:
                pixels[idx] = 255
                pixels[idx+1] = 215
                pixels[idx+2] = 0
                pixels[idx+3] = 255
            elif dx*dx + dy*dy <= (r+2)*(r+2):
                pixels[idx] = 200
                pixels[idx+1] = 170
                pixels[idx+2] = 0
                pixels[idx+3] = 255
            else:
                pixels[idx+3] = 0

def draw_enemy(pixels, w, h):
    for y in range(h):
        for x in range(w):
            idx = (y * w + x) * 4
            # Simple monster shape
            if 5 < x < w-5 and 5 < y < h-5:
                pixels[idx] = 150
                pixels[idx+1] = 30
                pixels[idx+2] = 150
                pixels[idx+3] = 255
            else:
                pixels[idx+3] = 0

def draw_hero(pixels, w, h):
    for y in range(h):
        for x in range(w):
            idx = (y * w + x) * 4
            # Body
            if 10 < x < w-10 and 0 < y < h*0.7:
                pixels[idx] = 230
                pixels[idx+1] = 70
                pixels[idx+2] = 70
                pixels[idx+3] = 255
            # Head
            elif 15 < x < w-15 and h*0.7 < y < h-5:
                pixels[idx] = 255
                pixels[idx+1] = 204
                pixels[idx+2] = 153
                pixels[idx+3] = 255
            else:
                pixels[idx+3] = 0

# Generate images
generate_simple_png(os.path.join(IMAGES_DIR, "btn_left.png"), 80, 80, draw_button)
generate_simple_png(os.path.join(IMAGES_DIR, "btn_right.png"), 80, 80, draw_button)
generate_simple_png(os.path.join(IMAGES_DIR, "btn_jump.png"), 80, 80, draw_button)
generate_simple_png(os.path.join(IMAGES_DIR, "btn_pause.png"), 40, 40, draw_button)
generate_simple_png(os.path.join(IMAGES_DIR, "coin.png"), 32, 32, draw_coin)
generate_simple_png(os.path.join(IMAGES_DIR, "enemy.png"), 40, 40, draw_enemy)
generate_simple_png(os.path.join(IMAGES_DIR, "hero.png"), 40, 50, draw_hero)

# Generate simple audio files
def generate_tone(filename, frequency, duration, volume=0.3, wave_type='sine'):
    sample_rate = 44100
    n_samples = int(sample_rate * duration)
    
    with wave.open(filename, 'wb') as wav:
        wav.setnchannels(1)
        wav.setsampwidth(2)
        wav.setframerate(sample_rate)
        
        for i in range(n_samples):
            t = i / sample_rate
            if wave_type == 'sine':
                sample = math.sin(2 * math.pi * frequency * t)
            elif wave_type == 'square':
                sample = 1 if math.sin(2 * math.pi * frequency * t) > 0 else -1
            elif wave_type == 'noise':
                sample = (hash(i) % 2000 - 1000) / 1000.0
            
            # Envelope
            envelope = 1.0
            if t < 0.01:
                envelope = t / 0.01
            elif t > duration - 0.1:
                envelope = (duration - t) / 0.1
            
            value = int(sample * volume * envelope * 32767)
            wav.writeframes(struct.pack('<h', value))

def generate_coin_sound(filename):
    # Rising tone for coin
    sample_rate = 44100
    duration = 0.2
    n_samples = int(sample_rate * duration)
    
    with wave.open(filename, 'wb') as wav:
        wav.setnchannels(1)
        wav.setsampwidth(2)
        wav.setframerate(sample_rate)
        
        for i in range(n_samples):
            t = i / sample_rate
            freq = 500 + t * 1500  # Rising frequency
            sample = math.sin(2 * math.pi * freq * t)
            envelope = 1.0 - t / duration
            value = int(sample * 0.3 * envelope * 32767)
            wav.writeframes(struct.pack('<h', value))

def generate_hurt_sound(filename):
    # Descending tone for hurt
    sample_rate = 44100
    duration = 0.3
    n_samples = int(sample_rate * duration)
    
    with wave.open(filename, 'wb') as wav:
        wav.setnchannels(1)
        wav.setsampwidth(2)
        wav.setframerate(sample_rate)
        
        for i in range(n_samples):
            t = i / sample_rate
            freq = 300 - t * 200
            sample = math.sin(2 * math.pi * freq * t)
            # Add some noise
            sample += (hash(i) % 200 - 100) / 1000.0
            envelope = 1.0 - t / duration
            value = int(sample * 0.4 * envelope * 32767)
            wav.writeframes(struct.pack('<h', value))

def generate_music(filename):
    # Simple looping background music
    sample_rate = 44100
    duration = 10.0  # 10 seconds loop
    n_samples = int(sample_rate * duration)
    
    # Simple melody notes (frequencies)
    melody = [261.63, 293.66, 329.63, 349.23, 392.00, 440.00, 493.88, 523.25]
    note_duration = duration / len(melody)
    
    with wave.open(filename, 'wb') as wav:
        wav.setnchannels(1)
        wav.setsampwidth(2)
        wav.setframerate(sample_rate)
        
        for i in range(n_samples):
            t = i / sample_rate
            note_idx = int(t / note_duration) % len(melody)
            freq = melody[note_idx]
            
            # Main melody
            sample = math.sin(2 * math.pi * freq * t) * 0.15
            
            # Bass line
            bass_freq = freq / 2
            sample += math.sin(2 * math.pi * bass_freq * t) * 0.1
            
            # Light percussion
            if int(t * 2) % 2 == 0 and int(t * 100) % 100 < 2:
                sample += 0.1 * math.sin(2 * math.pi * 100 * t)
            
            value = int(sample * 32767)
            wav.writeframes(struct.pack('<h', value))

# Generate sounds
generate_tone(os.path.join(SOUNDS_DIR, "jump.ogg"), 400, 0.15, 0.3, 'sine')
generate_coin_sound(os.path.join(SOUNDS_DIR, "coin.ogg"))
generate_hurt_sound(os.path.join(SOUNDS_DIR, "hurt.ogg"))
generate_tone(os.path.join(SOUNDS_DIR, "powerup.ogg"), 600, 0.2, 0.3, 'sine')
generate_music(os.path.join(MUSIC_DIR, "level1.ogg"))

# Generate a simple bitmap font descriptor for Arabic
font_desc = """info face="NotoSansArabic" size=32 bold=0 italic=0 charset="" unicode=1 stretchH=100 smooth=1 aa=1 padding=0,0,0,0 spacing=1,1 outline=0
common lineHeight=40 base=32 scaleW=512 scaleH=512 pages=1 packed=0 alphaChnl=1 redChnl=0 greenChnl=0 blueChnl=0
page id=0 file="arabic.png"
chars count=0
kernings count=0
"""

with open(os.path.join(FONTS_DIR, "arabic.fnt"), 'w') as f:
    f.write(font_desc)

# Generate a minimal placeholder font texture (1x1 transparent)
def generate_font_texture(filename):
    import zlib
    w, h = 512, 512
    pixels = bytearray(w * h * 4)  # All transparent
    
    with open(filename, 'wb') as f:
        f.write(b'\x89PNG\r\n\x1a\n')
        ihdr = struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)
        f.write(struct.pack('>I', len(ihdr)))
        f.write(b'IHDR')
        f.write(ihdr)
        f.write(struct.pack('>I', zlib.crc32(b'IHDR' + ihdr)))
        
        raw_data = bytearray()
        for y in range(h):
            raw_data.append(0)
            raw_data.extend(pixels[y*w*4:(y+1)*w*4])
        
        compressed = zlib.compress(raw_data, 9)
        f.write(struct.pack('>I', len(compressed)))
        f.write(b'IDAT')
        f.write(compressed)
        f.write(struct.pack('>I', zlib.crc32(b'IDAT' + compressed)))
        
        f.write(struct.pack('>I', 0))
        f.write(b'IEND')
        f.write(struct.pack('>I', zlib.crc32(b'IEND')))

generate_font_texture(os.path.join(FONTS_DIR, "arabic.png"))

print("All assets generated successfully!")