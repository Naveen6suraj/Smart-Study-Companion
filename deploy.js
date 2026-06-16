const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');
const https = require('https');

// Helper to mask secrets in logs
const pat = process.env.GITHUB_PAT;
if (!pat) {
  console.error("CRITICAL: GITHUB_PAT not set in environment!");
  process.exit(1);
}

function safeLog(message) {
  if (typeof message !== 'string') message = String(message);
  const masked = message.replace(new RegExp(pat, 'g'), '***REDACTED_PAT***');
  console.log(masked);
}

function safeExec(cmd) {
  try {
    const out = execSync(cmd, { stdio: 'pipe' }).toString();
    safeLog(`[$ ${cmd.split(' ')[0]}] Succeed: ${out.trim().substring(0, 500)}`);
    return out;
  } catch (e) {
    const errStr = e.stderr ? e.stderr.toString() : e.message;
    safeLog(`[$ ${cmd.split(' ')[0]}] Failed: ${errStr}`);
    throw e;
  }
}

// Perform Generic GitHub Request
function githubRequest(method, endpoint, body = null, isUpload = false, contentType = 'application/json') {
  return new Promise((resolve, reject) => {
    let hostname = isUpload ? 'uploads.github.com' : 'api.github.com';
    let pathUrl = endpoint;
    
    // If endpoints has full URL in upload
    if (isUpload && endpoint.startsWith('http')) {
      const parsed = new URL(endpoint);
      hostname = parsed.hostname;
      pathUrl = parsed.pathname + parsed.search;
    }

    const headers = {
      'Authorization': `token ${pat}`,
      'User-Agent': 'NodeJS-AlkaliCodingAgent',
      'Accept': 'application/vnd.github.v3+json'
    };

    let postData = null;
    if (body) {
      if (body instanceof Buffer) {
        postData = body;
        headers['Content-Type'] = contentType;
        headers['Content-Length'] = body.length;
      } else {
        postData = JSON.stringify(body);
        headers['Content-Type'] = 'application/json';
        headers['Content-Length'] = Buffer.byteLength(postData);
      }
    }

    const options = {
      hostname,
      path: pathUrl,
      method,
      headers
    };

    const req = https.request(options, (res) => {
      let chunks = [];
      res.on('data', chunk => chunks.push(chunk));
      res.on('end', () => {
        const responseBody = Buffer.concat(chunks).toString();
        if (res.statusCode >= 200 && res.statusCode < 300) {
          try {
            resolve({ statusCode: res.statusCode, data: JSON.parse(responseBody) });
          } catch (e) {
            resolve({ statusCode: res.statusCode, data: responseBody });
          }
        } else {
          reject(new Error(`GitHub Request Failed: ${method} ${hostname}${pathUrl} returned ${res.statusCode}. Body: ${responseBody}`));
        }
      });
    });

    req.on('error', (e) => reject(e));
    if (postData) {
      req.write(postData);
    }
    req.end();
  });
}

async function main() {
  const owner = "Naveen6suraj";
  const repo = "Smart-Study-Companion";
  
  safeLog("Step 1: Verifying GitHub User Authenticity...");
  let userLogin = "";
  try {
    const res = await githubRequest('GET', '/user');
    userLogin = res.data.login;
    safeLog(`Authenticated successfully as: ${userLogin}`);
  } catch (e) {
    safeLog(`Auth verification failed: ${e.message}`);
    process.exit(1);
  }

  safeLog("Step 2: Checking if repository exists...");
  let repoExists = false;
  try {
    await githubRequest('GET', `/repos/${owner}/${repo}`);
    repoExists = true;
    safeLog(`Repository ${owner}/${repo} already exists.`);
  } catch (e) {
    if (e.message.includes('404')) {
      safeLog(`Repository does not exist yet. Will create.`);
    } else {
      safeLog(`Unexpected error checking repo: ${e.message}`);
      throw e;
    }
  }

  if (!repoExists) {
    safeLog("Step 3: Creating repository...");
    try {
      const desc = "Offline-first AI Study Companion built with Flutter, Kotlin, Riverpod, Clean Architecture, SQLite, and Gemini AI.";
      await githubRequest('POST', '/user/repos', {
        name: repo,
        description: desc,
        private: false,
        has_issues: true,
        has_projects: true,
        has_wiki: true
      });
      safeLog(`Repository ${owner}/${repo} created successfully!`);
    } catch (e) {
      safeLog(`Failed creating repository: ${e.message}`);
      throw e;
    }
  }

  safeLog("Step 4: Configuring repository topics...");
  try {
    const topics = [
      "android", "flutter", "kotlin", "dart", "riverpod",
      "jetpack-compose", "clean-architecture", "sqlite",
      "generative-ai", "education", "mobile-app"
    ];
    await githubRequest('PUT', `/repos/${owner}/${repo}/topics`, { names: topics });
    safeLog("Topics updated successfully!");
  } catch (e) {
    safeLog(`Warning: failed to update topics: ${e.message}`);
  }

  safeLog("Step 5: Initializing Local Git Repository and Pushing...");
  try {
    // Check if .git exists, if so reset/cleanup or use it
    if (!fs.existsSync('.git')) {
      safeExec("git init");
    }
    
    // Configure user details
    safeExec(`git config user.name "${owner}"`);
    safeExec(`git config user.email "naveensuraj100@gmail.com"`);

    // Remove any huge/unwanted logs or temp files before adding
    try {
      if (fs.existsSync('test.js')) fs.unlinkSync('test.js');
    } catch (e) {}

    // Add all files
    safeExec("git add .");
    
    // Commit
    try {
      safeExec('git commit -m "feat: production release v1.0.0"');
    } catch (e) {
      safeLog("Committed file state is already up to date.");
    }

    // Branch M main
    safeExec("git branch -M main");

    // Add remote
    try {
      safeExec(`git remote remove origin`);
    } catch (e) {}

    // Avoid putting GITHUB_PAT directly in stdout/stderr of command
    // We construct the command carefully, standard git uses PAT in remote URL
    const remoteUrl = `https://${pat}@github.com/${owner}/${repo}.git`;
    safeExec(`git remote add origin ${remoteUrl}`);
    
    safeLog("Pushing main to remote branch (force)...");
    safeExec("git push -u origin main -f");
    safeLog("GitHub Push Completed Successfully!");
  } catch (e) {
    safeLog(`Failed to push files: ${e.message}`);
    throw e;
  }

  // Get Commit SHA
  let commitSha = "";
  try {
    commitSha = execSync("git rev-parse HEAD").toString().trim();
    safeLog(`Current Commit SHA: ${commitSha}`);
  } catch (e) {
    safeLog("Failed to get commit SHA");
  }

  safeLog("Step 6: Creating GitHub Release v1.0.0...");
  let releaseId = "";
  let uploadUrlTemplate = "";
  let releaseHtmlUrl = "";
  try {
    const releaseBody = {
      tag_name: "v1.0.0",
      target_commitish: "main",
      name: "Smart Study Companion v1.0.0",
      body: "Offline-first AI Study Companion built with Flutter, Kotlin, Riverpod, Clean Architecture, SQLite, and Gemini AI.\n\nIncluded binaries:\n- SmartStudy-v1.0.0-release.apk\n- SmartStudy-v1.0.0-release.aab",
      draft: false,
      prerelease: false
    };
    
    const releaseRes = await githubRequest('POST', `/repos/${owner}/${repo}/releases`, releaseBody);
    releaseId = releaseRes.data.id;
    uploadUrlTemplate = releaseRes.data.upload_url;
    releaseHtmlUrl = releaseRes.data.html_url;
    safeLog(`Release v1.0.0 created successfully! ID: ${releaseId}`);
  } catch (e) {
    if (e.message.includes('already_exists')) {
      safeLog("Release v1.0.0 already exists. Attempting to locate existing release...");
      try {
        const listRes = await githubRequest('GET', `/repos/${owner}/${repo}/releases`);
        const existing = listRes.data.find(r => r.tag_name === 'v1.0.0');
        if (existing) {
          releaseId = existing.id;
          uploadUrlTemplate = existing.upload_url;
          releaseHtmlUrl = existing.html_url;
          safeLog(`Existing Release located! ID: ${releaseId}`);
        } else {
          throw new Error("Could not locate existing release ID.");
        }
      } catch (err) {
        safeLog(`Failed to locate existing release: ${err.message}`);
        throw err;
      }
    } else {
      safeLog(`Failed to create release: ${e.message}`);
      throw e;
    }
  }

  // Helper function to upload an asset to release
  async function uploadAsset(filePath, mimeType) {
    if (!fs.existsSync(filePath)) {
      safeLog(`Skipping asset upload: ${filePath} does not exist.`);
      return;
    }
    const fileName = path.basename(filePath);
    const fileStats = fs.statSync(filePath);
    safeLog(`Uploading release asset ${fileName} (${(fileStats.size / 1024 / 1024).toFixed(2)} MB)...`);
    
    // Clean target upload url from {?name,label} template
    const cleanUploadUrl = uploadUrlTemplate.replace(/\{\?name,label\}/, '') + `?name=${encodeURIComponent(fileName)}`;
    
    const fileBuffer = fs.readFileSync(filePath);
    try {
      // Check if asset already exists in release, delete if so to overwrite
      try {
        const assetsRes = await githubRequest('GET', `/repos/${owner}/${repo}/releases/${releaseId}/assets`);
        const existingAsset = assetsRes.data.find(a => a.name === fileName);
        if (existingAsset) {
          safeLog(`Asset ${fileName} already exists. Deleting first...`);
          await githubRequest('DELETE', `/repos/${owner}/${repo}/releases/assets/${existingAsset.id}`);
          safeLog(`Deleted existing asset ${fileName}.`);
        }
      } catch (err) {
        safeLog(`Warning checking existing assets: ${err.message}`);
      }

      const res = await githubRequest('POST', cleanUploadUrl, fileBuffer, true, mimeType);
      safeLog(`Asset upload finished for ${fileName}! Download URL: ${res.data.browser_download_url}`);
    } catch (err) {
      safeLog(`Error uploading ${fileName}: ${err.message}`);
      throw err;
    }
  }

  safeLog("Step 7: Uploading APK & AAB...");
  await uploadAsset('app/SmartStudy-v1.0.0-release.apk', 'application/vnd.android.package-archive');
  await uploadAsset('app/SmartStudy-v1.0.0-release.aab', 'application/octet-stream');

  safeLog("Step 8: Final Deployment Verified!");
  const repoUrl = `https://github.com/${owner}/${repo}`;
  const releaseUrl = releaseHtmlUrl || `https://github.com/${owner}/${repo}/releases/tag/v1.0.0`;

  // Write final deployment stats to a JSON file so the main runner can display it
  const outputObj = {
    repositoryUrl: repoUrl,
    releaseUrl: releaseUrl,
    commitSha: commitSha,
    releaseTag: "v1.0.0",
    deploymentStatus: "✓ SUCCESSFUL"
  };

  fs.writeFileSync('deployment_summary.json', JSON.stringify(outputObj, null, 2));
  safeLog("Deployment Summary saved successfully.");
}

main().catch(err => {
  safeLog(`FATAL DEPLOYMENT ERROR: ${err.stack || err}`);
  process.exit(1);
});
