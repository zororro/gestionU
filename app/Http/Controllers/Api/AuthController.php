<?php

namespace App\Http\Controllers\Api;

use App\Models\User;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class AuthController extends AuthApiController
{
    public function register(Request $request): JsonResponse
    {
        return parent::register($request);
    }

    public function user(Request $request): JsonResponse
    {
        return response()->json($request->user());
    }

    public function user_list(): JsonResponse
    {
        return response()->json(User::query()->get());
    }
}
