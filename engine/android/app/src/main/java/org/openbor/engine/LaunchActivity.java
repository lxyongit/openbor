/*
 * OpenBOR - http://www.chronocrash.com
 * -----------------------------------------------------------------------
 * All rights reserved, see LICENSE in OpenBOR root for details.
 */

package org.openbor.engine;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.widget.Toast;

/**
 * Receives third-party game launches before SDL is initialized.
 *
 * <p>OpenBOR opens the supplied pak during native startup. Requesting storage
 * access from {@link GameActivity} is too late: the native thread can already
 * have failed to open the file and exited. This activity obtains access first,
 * then forwards the original intent to the SDL activity.</p>
 */
public class LaunchActivity extends Activity {
  private static final int STORAGE_PERMISSION_CODE = 23;
  private static final int MANAGE_STORAGE_PERMISSION_CODE = 24;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    launchWhenStorageIsReady();
  }

  private boolean hasStorageAccess() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      return Environment.isExternalStorageManager();
    }

    return Build.VERSION.SDK_INT < Build.VERSION_CODES.M
        || checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
            == PackageManager.PERMISSION_GRANTED;
  }

  private void launchWhenStorageIsReady() {
    if (hasStorageAccess()) {
      launchGame();
      return;
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      Intent settingsIntent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
      settingsIntent.setData(Uri.parse("package:" + getPackageName()));
      try {
        startActivityForResult(settingsIntent, MANAGE_STORAGE_PERMISSION_CODE);
      } catch (Exception e) {
        startActivityForResult(
            new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION),
            MANAGE_STORAGE_PERMISSION_CODE);
      }
      return;
    }

    requestPermissions(
        new String[] {
          Manifest.permission.READ_EXTERNAL_STORAGE,
          Manifest.permission.WRITE_EXTERNAL_STORAGE
        },
        STORAGE_PERMISSION_CODE);
  }

  private void launchGame() {
    Intent gameIntent = new Intent(getIntent());
    gameIntent.setClass(this, GameActivity.class);
    gameIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    startActivity(gameIntent);
    finish();
  }

  @Override
  public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);

    if (requestCode == STORAGE_PERMISSION_CODE) {
      if (hasStorageAccess()) {
        launchGame();
      } else {
        Toast.makeText(this, "Storage access is required to load external game files.", Toast.LENGTH_LONG).show();
        finish();
      }
    }
  }

  @Override
  protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    if (requestCode == MANAGE_STORAGE_PERMISSION_CODE) {
      if (hasStorageAccess()) {
        launchGame();
      } else {
        Toast.makeText(this, "All files access is required to load external game files.", Toast.LENGTH_LONG).show();
        finish();
      }
    }
  }
}
