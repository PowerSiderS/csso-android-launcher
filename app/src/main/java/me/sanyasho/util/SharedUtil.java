/*
 * csso-android-launcher
 * Copyright (C) 2024  SanyaSho
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package me.sanyasho.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

public class SharedUtil
{
	public static String TAG = "SharedUtil";

	public static void startBrowser( Context ctx, String url )
	{
		Intent browserIntent = new Intent( Intent.ACTION_VIEW, Uri.parse( url ) );
		ctx.startActivity( browserIntent );
	}

	public static String prepareArgv( String oldargv )
	{
		StringBuilder sb = new StringBuilder();

		String[] oldargvarr = oldargv.split( " " );
		for( String str : oldargvarr )
			sb.append( str ).append( " " );

		String newargv = sb.toString();
		Log.d( TAG, String.format( "prepareArgv( %s ): %s", oldargv, newargv ) );
		return newargv;
	}
}
