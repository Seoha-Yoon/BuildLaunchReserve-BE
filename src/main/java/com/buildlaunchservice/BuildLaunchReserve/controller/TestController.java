package com.buildlaunchservice.BuildLaunchReserve.controller;

import com.buildlaunchservice.BuildLaunchReserve.constant.SuccessResponseStatus;
import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.model.ResponseDto;
import com.buildlaunchservice.BuildLaunchReserve.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
@Tag(name = "테스트", description = "테스트 위한 임시 API")
public class TestController {

    @Operation(summary = "성공 테스트1", description = "response body가 없는 성공 response 테스트 입니다")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "BAD REQUEST")
    })
    @GetMapping("/success-test1")
    public ResponseEntity successTest1(){
        return ResponseUtil.createSuccessResponse(SuccessResponseStatus.SUCCESS);
    }

    @Operation(summary = "성공 테스트2", description = "response body가 있는 성공 response 테스트 입니다")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = ResponseDto.class))),
    })
    @GetMapping("/success-test2")
    public ResponseEntity successTest2(){
        TmpDto data = new TmpDto("testVal1", "testVal2");
        return ResponseUtil.createSuccessResponse(SuccessResponseStatus.SUCCESS, data);
    }

    @Operation(summary = "Error 테스트1", description = "System Exception response 테스트 입니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "500", description = "INTERNAL_SERVER_ERROR")
    })
    @GetMapping("/error-test1")
    public void errorTest(HttpServletRequest request) throws Exception {
        if(true){
            throw new RestApiException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    @Operation(summary = "Error 테스트2", description = "swagger 적용 test입니다.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "DUPLICATE_EMAIL", content = @Content(schema = @Schema(implementation = ResponseDto.class)))
    })
    @GetMapping("/business-error-test1")
    public void businessErrorTest(HttpServletRequest request) throws Exception {
        if(true){
            throw new RestApiException(ErrorCode.DUPLICATE_EMAIL);
        }
    }

    @Getter
    @AllArgsConstructor
    private class TmpDto {
        private String value1;
        private String value2;
    }
}
