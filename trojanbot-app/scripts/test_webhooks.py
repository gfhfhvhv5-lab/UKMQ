#!/usr/bin/env python3
"""
Test script to send sample data to TrojanBot webhook endpoints with HMAC signatures.
"""

import json
import hmac
import hashlib
import requests
import sys
from typing import Dict, Any

# Configuration
WEBHOOK_BASE_URL = "http://localhost:9000/webhooks"
WEBHOOK_SECRET = "changeme"

def compute_signature(payload: bytes, secret: str) -> str:
    """Compute HMAC-SHA256 signature for webhook payload."""
    return hmac.new(
        secret.encode('utf-8'), 
        payload, 
        hashlib.sha256
    ).hexdigest()

def send_webhook(endpoint: str, data: Dict[str, Any], secret: str) -> bool:
    """Send webhook with HMAC signature."""
    url = f"{WEBHOOK_BASE_URL}/{endpoint}"
    payload = json.dumps(data, separators=(',', ':')).encode('utf-8')
    signature = f"sha256={compute_signature(payload, secret)}"
    
    headers = {
        'Content-Type': 'application/json',
        'X-Hub-Signature': signature
    }
    
    try:
        response = requests.post(url, data=payload, headers=headers, timeout=10)
        print(f"POST {endpoint}: {response.status_code} - {response.text}")
        return response.status_code == 200
    except requests.RequestException as e:
        print(f"Error sending to {endpoint}: {e}")
        return False

def load_jsonl_samples(file_path: str):
    """Load JSONL file and return list of JSON objects."""
    samples = []
    try:
        with open(file_path, 'r') as f:
            for line in f:
                line = line.strip()
                if line:
                    samples.append(json.loads(line))
    except FileNotFoundError:
        print(f"Warning: {file_path} not found")
    except json.JSONDecodeError as e:
        print(f"Error parsing {file_path}: {e}")
    return samples

def main():
    """Main test function."""
    print("TrojanBot Webhook Test Script")
    print("="*40)
    
    # Test DEX events
    print("\n1. Testing DEX token events...")
    dex_samples = load_jsonl_samples("test_data/dex_samples.jsonl")
    for sample in dex_samples:
        send_webhook("dex/token_new", sample, WEBHOOK_SECRET)
    
    # Test social messages  
    print("\n2. Testing social messages...")
    social_samples = load_jsonl_samples("test_data/social_samples.jsonl")
    for sample in social_samples:
        send_webhook("social/message", sample, WEBHOOK_SECRET)
    
    # Test health endpoint
    print("\n3. Testing health endpoint...")
    try:
        response = requests.get(f"{WEBHOOK_BASE_URL}/health", timeout=10)
        print(f"GET health: {response.status_code} - {response.text}")
    except requests.RequestException as e:
        print(f"Error checking health: {e}")
    
    print("\nTest completed!")

if __name__ == "__main__":
    main()
